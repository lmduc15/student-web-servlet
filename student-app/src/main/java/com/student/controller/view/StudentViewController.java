package com.student.controller.view;

import com.student.config.DatabaseConnection;
import com.student.dao.ClassroomDAO;
import com.student.dao.StudentDAO;
import com.student.dao.impl.ClassroomDAOImpl;
import com.student.dao.impl.StudentDAOImpl;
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

public class StudentViewController extends HttpServlet {
    private final DataSource dataSource = DatabaseConnection.getDataSource();

    private final ClassroomDAO classroomDAO = new ClassroomDAOImpl(dataSource);

    private final StudentDAO studentDAO = new StudentDAOImpl(dataSource);

    private final ClassroomService classroomService = new ClassroomServiceImpl(classroomDAO, studentDAO);
    private final StudentService studentService = new StudentServiceImpl(studentDAO, classroomService);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if (action == null || "list".equals(action)) {
            req.getRequestDispatcher("/WEB-INF/views/student/list.jsp").forward(req, resp);
//        } else if ("add".equals(action)) {
//            List<ClassroomDTO> classroomDTOList = classroomService.getClassrooms();
//            req.setAttribute("classrooms", classroomDTOList);
//            req.getRequestDispatcher("/WEB-INF/views/student/form.jsp").forward(req, resp);
//        } else if ("edit".equals(action)) {
//            Integer studentId = Integer.valueOf(req.getParameter("id"));
//
//            Optional<StudentDTO> studentDTOOptional = studentService.findById(studentId);
//
//            if (studentDTOOptional.isPresent()) {
//                StudentDTO studentDTO = studentDTOOptional.get();
//                List<ClassroomDTO> classroomDTOList = classroomService.getClassrooms();
//                req.setAttribute("student", studentDTO);
//                req.setAttribute("classrooms", classroomDTOList);
//                req.getRequestDispatcher("/WEB-INF/views/student/form.jsp").forward(req, resp);
//            } else {
//                resp.sendRedirect(req.getContextPath() + "/students");
//            }
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }

    }

//    @Override
//    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
//            throws ServletException, IOException {
//        req.setCharacterEncoding("UTF-8");
//
//        String action = req.getParameter("action");
//
//        if ("add".equals(action)) {
//
//            Integer studentId = Integer.valueOf(req.getParameter("studentId"));
//            String name = req.getParameter("name");
//            Integer age = Integer.valueOf(req.getParameter("age"));
//            Integer classroomId = Integer.valueOf(req.getParameter("classroomId"));
//
//            Optional<ClassroomDTO> classroomOptional = classroomService.findById(classroomId);
//
//            if (classroomOptional.isPresent()) {
//                ClassroomDTO classroom = classroomOptional.get();
//
//                StudentDTO student = new StudentDTO(studentId, name, age, classroom);
//
//                studentService.addStudent(student);
//            }
//
//        } else if ("edit".equals(action)) {
//            // data lấy từ input sau khi submit được gửi trong request
//            Integer studentId = Integer.valueOf(req.getParameter("studentId"));
//            String name = req.getParameter("name");
//            Integer age = Integer.valueOf(req.getParameter("age"));
//            Integer classroomId = Integer.valueOf(req.getParameter("classroomId"));
//
//            Optional<ClassroomDTO> classroomOptional = classroomService.findById(classroomId);
//
//            if (classroomOptional.isPresent()) {
//                ClassroomDTO classroom = classroomOptional.get();
//
//                StudentDTO student = new StudentDTO(studentId, name, age, classroom);
//
//                studentService.updateStudent(student);
//            }
//
//        } else if ("delete".equals(action)) {
//
//            Integer studentId = Integer.valueOf(req.getParameter("studentId"));
//
//            studentService.deleteStudent(studentId);
//        }
//
//        resp.sendRedirect(req.getContextPath() + "/students");
//    }
}
