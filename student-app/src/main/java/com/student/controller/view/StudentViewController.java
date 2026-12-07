package com.student.controller.view;

import com.student.config.DatabaseConnection;
import com.student.dao.ClassroomDAO;
import com.student.dao.StudentDAO;
import com.student.dao.impl.ClassroomDAOImpl;
import com.student.dao.impl.StudentDAOImpl;
import com.student.model.ClassroomDTO;
import com.student.model.StudentDTO;
import com.student.service.ClassroomService;
import com.student.service.StudentService;
import com.student.service.impl.ClassroomServiceImpl;
import com.student.service.impl.StudentServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Controller cho sinh viên, map tại /students (xem web.xml).
 *
 * Đây là View Controller (package controller.view): phục vụ trình duyệt, trả về HTML bằng cách
 * forward sang JSP (GET) hoặc redirect theo PRG (POST). Không trả JSON — việc đó sẽ thuộc
 * REST Controller trong package controller.rest (chưa làm).
 * Trước đây class này tên StudentServlet trong package controller; logic giữ nguyên.
 */
public class StudentViewController extends HttpServlet {
    private final DataSource dataSource = DatabaseConnection.getDataSource();

    private final ClassroomDAO classroomDAO = new ClassroomDAOImpl(dataSource);

    private final StudentDAO studentDAO = new StudentDAOImpl(dataSource);

    private final ClassroomService classroomService = new ClassroomServiceImpl(classroomDAO, studentDAO);
    private final StudentService studentService = new StudentServiceImpl(studentDAO, classroomService);
    // TODO: Servlet cần dùng StudentService và ClassroomService (ví dụ: lấy danh sách lớp cho form).
    //       Khai báo ở đâu? Lưu ý Tomcat chỉ tạo MỘT instance Servlet cho mọi request.

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // TODO: Xử lý các trang chỉ đọc/hiển thị: danh sách sinh viên, form thêm, form sửa.
        //       Làm sao phân biệt người dùng muốn trang nào? (gợi ý: request parameter)
        // TODO: Lấy dữ liệu từ service (getStudents, findById, classroomService.getClassrooms cho dropdown),
        //       setAttribute rồi forward tới /WEB-INF/views/student/...
        String action = req.getParameter("action");

        if (action == null) {
            List<StudentDTO> studentDTOList = studentService.getStudents();
            req.setAttribute("list", studentDTOList);
            req.getRequestDispatcher("/WEB-INF/views/student/list.jsp").forward(req, resp);
        } else if (action.equals("add")) {
            List<ClassroomDTO> classroomDTOList = classroomService.getClassrooms();
            req.setAttribute("classrooms", classroomDTOList);
            req.getRequestDispatcher("/WEB-INF/views/student/form.jsp").forward(req, resp);
        } else if (action.equals("edit")) {
            Integer studentId = Integer.valueOf(req.getParameter("id"));

            Optional<StudentDTO> studentDTOOptional = studentService.findById(studentId);

            if (studentDTOOptional.isPresent()) {
                StudentDTO studentDTO = studentDTOOptional.get();
                List<ClassroomDTO> classroomDTOList = classroomService.getClassrooms();
                req.setAttribute("student", studentDTO);
                req.setAttribute("classrooms", classroomDTOList);
                req.getRequestDispatcher("/WEB-INF/views/student/form.jsp").forward(req, resp);
            } else {
                resp.sendRedirect(req.getContextPath() + "/students");
            }
        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // TODO: Xử lý thao tác làm thay đổi dữ liệu: thêm, sửa, xoá.
        // TODO: Đọc parameter (luôn là String) -> chuyển kiểu -> gọi addStudent/updateStudent/deleteStudent.
        //       Nhập "abc" vào ô tuổi thì sao? (Bản console có InputValidation.readInt, web thì chưa có.)
        // TODO: Sau khi POST thành công nên forward hay redirect? Thử F5 sau khi thêm để thấy khác biệt.
        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");

        if ("add".equals(action)) {

            Integer studentId = Integer.valueOf(req.getParameter("studentId"));
            String name = req.getParameter("name");
            Integer age = Integer.valueOf(req.getParameter("age"));
            Integer classroomId = Integer.valueOf(req.getParameter("classroomId"));

            Optional<ClassroomDTO> classroomOptional = classroomService.findById(classroomId);

            if (classroomOptional.isPresent()) {
                ClassroomDTO classroom = classroomOptional.get();

                StudentDTO student = new StudentDTO(studentId, name, age, classroom);

                studentService.addStudent(student);
            }

        } else if ("edit".equals(action)) {
            // data lấy từ input sau khi submit được gửi trong request
            Integer studentId = Integer.valueOf(req.getParameter("studentId"));
            String name = req.getParameter("name");
            Integer age = Integer.valueOf(req.getParameter("age"));
            Integer classroomId = Integer.valueOf(req.getParameter("classroomId"));

            Optional<ClassroomDTO> classroomOptional = classroomService.findById(classroomId);

            if (classroomOptional.isPresent()) {
                ClassroomDTO classroom = classroomOptional.get();

                StudentDTO student = new StudentDTO(studentId, name, age, classroom);

                studentService.updateStudent(student);
            }

        } else if ("delete".equals(action)) {

            Integer studentId = Integer.valueOf(req.getParameter("studentId"));

            studentService.deleteStudent(studentId);
        }

        resp.sendRedirect(req.getContextPath() + "/students");
    }
}
