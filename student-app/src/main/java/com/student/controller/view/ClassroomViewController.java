package com.student.controller.view;

import com.student.config.DatabaseConnection;
import com.student.dao.ClassroomDAO;
import com.student.dao.StudentDAO;
import com.student.dao.impl.ClassroomDAOImpl;
import com.student.dao.impl.StudentDAOImpl;
import com.student.model.ClassroomDTO;
import com.student.model.StudentDTO;
import com.student.service.ClassroomService;
import com.student.service.impl.ClassroomServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Controller cho lớp học, map tại /classrooms (xem web.xml).
 *
 * View Controller (package controller.view): trả HTML bằng cách forward sang JSP, không trả JSON.
 *
 * Các URL:
 *   GET  /classrooms                      -> danh sách lớp          (classroom/list.jsp)
 *   GET  /classrooms?action=add           -> form thêm lớp           (classroom/form.jsp)
 *   GET  /classrooms?action=edit&id=1     -> form sửa lớp            (classroom/form.jsp)
 *   GET  /classrooms?action=detail&id=1   -> sinh viên trong lớp     (classroom/detail.jsp)
 *   POST /classrooms  action=add|edit|delete -> thay đổi dữ liệu rồi redirect (PRG)
 *
 * Cách báo kết quả cho người dùng:
 *   - Thành công / lỗi khi xoá: lưu thông báo vào SESSION rồi redirect về danh sách.
 *     Vì sau redirect là một request MỚI, request attribute cũ đã mất; session thì còn.
 *     list.jsp hiển thị xong sẽ xoá thông báo khỏi session (gọi là "flash message").
 *   - Lỗi khi thêm/sửa: KHÔNG redirect mà forward lại form, kèm dữ liệu người dùng đã nhập,
 *     để họ sửa tiếp mà không phải gõ lại.
 *
 * Service báo lỗi nghiệp vụ bằng IllegalArgumentException (xem ClassroomServiceImpl),
 * nên Controller bắt đúng loại exception đó và lấy getMessage() để hiển thị.
 */
public class ClassroomViewController extends HttpServlet {

    private static final String LIST_VIEW = "/WEB-INF/views/classroom/list.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/classroom/form.jsp";
    private static final String DETAIL_VIEW = "/WEB-INF/views/classroom/detail.jsp";

    // Tomcat chỉ tạo MỘT instance Servlet dùng chung cho mọi request, nên các field này
    // cũng chỉ được tạo một lần. Chúng không lưu dữ liệu riêng của request nào -> dùng chung an toàn.
    // Field được khởi tạo khi Tomcat tạo Servlet, lúc đó DatabaseContextListener đã tạo pool xong.
    // Cách tạo giống StudentViewController.
    private final DataSource dataSource = DatabaseConnection.getDataSource();
    private final ClassroomDAO classroomDAO = new ClassroomDAOImpl(dataSource);
    private final StudentDAO studentDAO = new StudentDAOImpl(dataSource);
    private final ClassroomService classroomService = new ClassroomServiceImpl(classroomDAO, studentDAO);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Phân biệt trang cần hiển thị bằng request parameter "action".
        String action = req.getParameter("action");

        if (action == null) {
            showList(req, resp);
        } else if ("add".equals(action)) {
            // Form trống: không setAttribute "classroom" -> form.jsp hiểu là chế độ Thêm.
            req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
        } else if ("edit".equals(action)) {
            showEditForm(req, resp);
        } else if ("detail".equals(action)) {
            showDetail(req, resp);
        } else {
            // action lạ (gõ tay trên URL) -> quay về danh sách.
            resp.sendRedirect(req.getContextPath() + "/classrooms");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Phải gọi TRƯỚC getParameter đầu tiên, nếu không tiếng Việt có dấu sẽ bị lỗi font.
        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");

        if ("add".equals(action)) {
            addClassroom(req, resp);
        } else if ("edit".equals(action)) {
            updateClassroom(req, resp);
        } else if ("delete".equals(action)) {
            deleteClassroom(req, resp);
        } else {
            resp.sendRedirect(req.getContextPath() + "/classrooms");
        }
    }

    // ===================== GET =====================

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<ClassroomDTO> classrooms = classroomService.getClassrooms();
        req.setAttribute("classrooms", classrooms);
        req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer classroomId = parseInteger(req.getParameter("id"));
        Optional<ClassroomDTO> classroomOptional =
                classroomId == null ? Optional.empty() : classroomService.findById(classroomId);

        if (classroomOptional.isEmpty()) {
            redirectWithError(req, resp, "Lớp học không tồn tại!");
            return;
        }

        // Có "classroom" -> form.jsp điền sẵn dữ liệu và hiểu là chế độ Sửa.
        req.setAttribute("classroom", classroomOptional.get());
        req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer classroomId = parseInteger(req.getParameter("id"));
        Optional<ClassroomDTO> classroomOptional =
                classroomId == null ? Optional.empty() : classroomService.findById(classroomId);

        if (classroomOptional.isEmpty()) {
            redirectWithError(req, resp, "Lớp học không tồn tại!");
            return;
        }

        // Thông tin lớp lấy từ bảng classrooms, danh sách sinh viên lấy từ bảng students.
        List<StudentDTO> students = classroomService.getStudentsInClassroom(classroomId);

        req.setAttribute("classroom", classroomOptional.get());
        req.setAttribute("students", students);
        req.getRequestDispatcher(DETAIL_VIEW).forward(req, resp);
    }

    // ===================== POST =====================

    private void addClassroom(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Thêm mới: không đọc id, vì classroom_id do MySQL tự tăng (AUTO_INCREMENT).
        ClassroomDTO classroom = readClassroomFromRequest(req, null);

        // Sĩ số không phải số nguyên -> báo lỗi ngay, không gọi Service
        // (DAO dùng ps.setInt(...) nên không nhận được null).
        if (classroom.getQuantity() == null) {
            showFormWithError(req, resp, classroom, "Sĩ số phải là số nguyên!");
            return;
        }

        try {
            classroomService.addClassroom(classroom);
            redirectWithMessage(req, resp, "Thêm lớp học thành công!");
        } catch (IllegalArgumentException e) {
            // Lỗi nghiệp vụ do Service ném ra (ví dụ: tên lớp để trống).
            showFormWithError(req, resp, classroom, e.getMessage());
        }
    }

    private void updateClassroom(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer classroomId = parseInteger(req.getParameter("classroomId"));
        if (classroomId == null) {
            redirectWithError(req, resp, "Lớp học không tồn tại!");
            return;
        }

        ClassroomDTO classroom = readClassroomFromRequest(req, classroomId);

        if (classroom.getQuantity() == null) {
            showFormWithError(req, resp, classroom, "Sĩ số phải là số nguyên!");
            return;
        }

        try {
            classroomService.updateClassroom(classroom);
            redirectWithMessage(req, resp, "Cập nhật lớp học thành công!");
        } catch (IllegalArgumentException e) {
            showFormWithError(req, resp, classroom, e.getMessage());
        }
    }

    private void deleteClassroom(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        Integer classroomId = parseInteger(req.getParameter("classroomId"));

        try {
            // Quy tắc "không xoá lớp còn sinh viên" nằm trong Service, Controller không tự kiểm tra.
            classroomService.deleteClassroom(classroomId);
            redirectWithMessage(req, resp, "Xoá lớp học thành công!");
        } catch (IllegalArgumentException e) {
            // Xoá nằm ngay trên trang danh sách (không có form riêng) -> báo lỗi ở danh sách.
            redirectWithError(req, resp, e.getMessage());
        }
    }

    // ===================== Hàm hỗ trợ =====================

    /** Đọc dữ liệu form thành DTO. Sĩ số nhập sai -> quantity = null. */
    private ClassroomDTO readClassroomFromRequest(HttpServletRequest req, Integer classroomId) {
        String classroomName = req.getParameter("classroomName");
        Integer quantity = parseInteger(req.getParameter("quantity"));
        return new ClassroomDTO(classroomId, classroomName, quantity);
    }

    /**
     * Parameter trong request luôn là String. Chuyển sang Integer, trả về null nếu rỗng
     * hoặc không phải số (ví dụ "abc"), thay vì để NumberFormatException văng ra trình duyệt.
     */
    private Integer parseInteger(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Forward lại form, giữ dữ liệu đã nhập và kèm thông báo lỗi. */
    private void showFormWithError(HttpServletRequest req, HttpServletResponse resp,
                                   ClassroomDTO classroom, String error)
            throws ServletException, IOException {
        req.setAttribute("classroom", classroom);
        req.setAttribute("error", error);
        req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
    }

    /** Lưu thông báo thành công vào session rồi redirect về danh sách (PRG). */
    private void redirectWithMessage(HttpServletRequest req, HttpServletResponse resp, String message)
            throws IOException {
        req.getSession().setAttribute("message", message);
        resp.sendRedirect(req.getContextPath() + "/classrooms");
    }

    /** Lưu thông báo lỗi vào session rồi redirect về danh sách. */
    private void redirectWithError(HttpServletRequest req, HttpServletResponse resp, String error)
            throws IOException {
        req.getSession().setAttribute("error", error);
        resp.sendRedirect(req.getContextPath() + "/classrooms");
    }
}
