package com.student.controller.rest;

import com.student.config.DatabaseConnection;
import com.student.controller.rest.dto.ClassroomResponse;
import com.student.controller.rest.dto.StudentResponse;
import com.student.dao.ClassroomDAO;
import com.student.dao.StudentDAO;
import com.student.dao.impl.ClassroomDAOImpl;
import com.student.dao.impl.StudentDAOImpl;
import com.student.exception.ConflictException;
import com.student.exception.NotFoundException;
import com.student.model.ClassroomDTO;
import com.student.service.ClassroomService;
import com.student.service.impl.ClassroomServiceImpl;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller cho lớp học, map tại /api/classrooms/* (xem web.xml). Trả JSON, KHÔNG forward JSP.
 *
 * Dùng chung ClassroomService với ClassroomViewController, nhưng hai Controller không gọi lẫn nhau:
 *   Trang  GET /classrooms       -> ClassroomViewController -> Service -> forward JSP (HTML)
 *   API    GET /api/classrooms   -> ClassroomRestController -> Service -> JSON
 *
 * Các endpoint (bước ①: đọc + xoá; POST/PUT làm ở bước ②):
 *   GET    /api/classrooms                 200  [ {lớp}, ... ]
 *   GET    /api/classrooms/{id}            200  {lớp}                 | 400 id sai | 404 không có
 *   GET    /api/classrooms/{id}/students   200  [ {sinh viên}, ... ]  | 400 | 404
 *   DELETE /api/classrooms/{id}            204  (không body)          | 400 | 404 | 409 lớp còn sinh viên
 *
 * Khác View Controller: hành động nằm ở HTTP METHOD (GET/DELETE) và id nằm trong ĐƯỜNG DẪN (/api/classrooms/7),
 * không dùng ?action=...&id=... Lỗi luôn trả JSON { "message": "..." } kèm status, không redirect.
 */
public class ClassroomRestController extends HttpServlet {

    // Giống View Controller: một instance Servlet cho mọi request, các field chỉ chứa đối tượng dùng chung.
    private final DataSource dataSource = DatabaseConnection.getDataSource();
    private final ClassroomDAO classroomDAO = new ClassroomDAOImpl(dataSource);
    private final StudentDAO studentDAO = new StudentDAOImpl(dataSource);
    private final ClassroomService classroomService = new ClassroomServiceImpl(classroomDAO, studentDAO);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String[] parts = splitPath(req);

            if (parts.length == 0) {
                // GET /api/classrooms
                List<ClassroomResponse> body = classroomService.getClassrooms().stream()
                        .map(ClassroomResponse::from)
                        .toList();
                JsonResponses.writeJson(resp, HttpServletResponse.SC_OK, body);

            } else if (parts.length == 1) {
                // GET /api/classrooms/{id}
                ClassroomDTO classroom = findClassroomOrThrow(parseId(parts[0]));
                JsonResponses.writeJson(resp, HttpServletResponse.SC_OK, ClassroomResponse.from(classroom));

            } else if (parts.length == 2 && "students".equals(parts[1])) {
                // GET /api/classrooms/{id}/students
                // Kiểm tra lớp tồn tại trước: lớp không có -> 404; lớp có nhưng chưa ai -> 200 với mảng rỗng [].
                Integer id = parseId(parts[0]);
                findClassroomOrThrow(id);
                List<StudentResponse> body = classroomService.getStudentsInClassroom(id).stream()
                        .map(StudentResponse::from)
                        .toList();
                JsonResponses.writeJson(resp, HttpServletResponse.SC_OK, body);

            } else {
                throw new NotFoundException("Không tìm thấy đường dẫn API.");
            }
        } catch (RuntimeException e) {
            writeServiceError(resp, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String[] parts = splitPath(req);

            if (parts.length == 0) {
                // DELETE /api/classrooms (không có id): không cho xoá cả danh sách.
                resp.setHeader("Allow", "GET");
                JsonResponses.writeError(resp, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Không hỗ trợ xoá toàn bộ danh sách lớp.");
                return;
            }
            if (parts.length != 1) {
                throw new NotFoundException("Không tìm thấy đường dẫn API.");
            }

            // DELETE /api/classrooms/{id}
            // Quy tắc "không tồn tại" (404) và "còn sinh viên" (409) nằm trong Service;
            // Controller chỉ đổi loại exception thành HTTP status (xem writeServiceError).
            classroomService.deleteClassroom(parseId(parts[0]));
            JsonResponses.writeNoContent(resp);

        } catch (RuntimeException e) {
            writeServiceError(resp, e);
        }
    }

    // Bước ② sẽ cài doPost (tạo lớp) và doPut (sửa lớp). Tạm trả 405 dạng JSON thay vì trang lỗi HTML
    // mặc định của HttpServlet, để JS luôn đọc được { "message": ... }.
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        writeNotSupportedYet(resp);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        writeNotSupportedYet(resp);
    }

    // ===================== Hàm hỗ trợ =====================

    /**
     * Tách phần đuôi URL sau /api/classrooms thành các đoạn.
     * req.getPathInfo() trả về phần khớp với dấu * trong url-pattern "/api/classrooms/*":
     *   /api/classrooms              -> pathInfo = null           -> []
     *   /api/classrooms/             -> pathInfo = "/"            -> []
     *   /api/classrooms/7            -> pathInfo = "/7"           -> ["7"]
     *   /api/classrooms/7/students   -> pathInfo = "/7/students"  -> ["7", "students"]
     */
    private String[] splitPath(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            return new String[0];
        }
        return pathInfo.substring(1).split("/");
    }

    /** id trên URL là chuỗi; không phải số nguyên dương -> 400 (IllegalArgumentException). */
    private Integer parseId(String value) {
        try {
            int id = Integer.parseInt(value);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
            // rơi xuống throw bên dưới
        }
        throw new IllegalArgumentException("Mã lớp không hợp lệ: " + value);
    }

    /** Service trả Optional cho findById; REST cần 404 khi không có -> đổi thành NotFoundException. */
    private ClassroomDTO findClassroomOrThrow(Integer id) {
        Optional<ClassroomDTO> classroom = classroomService.findById(id);
        return classroom.orElseThrow(() -> new NotFoundException("Lớp học không tồn tại!"));
    }

    /**
     * Đổi exception thành HTTP status + JSON lỗi. THỨ TỰ instanceof quan trọng: lớp con phải kiểm tra
     * trước lớp cha, vì NotFoundException/ConflictException cũng LÀ IllegalArgumentException.
     */
    private void writeServiceError(HttpServletResponse resp, RuntimeException e) throws IOException {
        if (e instanceof NotFoundException) {
            JsonResponses.writeError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } else if (e instanceof ConflictException) {
            JsonResponses.writeError(resp, HttpServletResponse.SC_CONFLICT, e.getMessage());
        } else if (e instanceof IllegalArgumentException) {
            JsonResponses.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } else {
            // Lỗi không lường trước (ví dụ mất kết nối DB): ghi chi tiết vào log server,
            // còn client chỉ nhận thông báo chung — không lộ stack trace hay câu SQL ra ngoài.
            log("Lỗi không mong đợi ở " + getClass().getSimpleName(), e);
            JsonResponses.writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Có lỗi xảy ra ở server, vui lòng thử lại sau.");
        }
    }

    private void writeNotSupportedYet(HttpServletResponse resp) throws IOException {
        resp.setHeader("Allow", "GET, DELETE");
        JsonResponses.writeError(resp, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "Chưa hỗ trợ phương thức này (sẽ làm ở bước ②).");
    }
}
