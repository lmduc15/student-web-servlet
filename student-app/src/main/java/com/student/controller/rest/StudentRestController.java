package com.student.controller.rest;

import com.student.config.DatabaseConnection;
import com.student.dao.ClassroomDAO;
import com.student.dao.StudentDAO;
import com.student.dao.impl.ClassroomDAOImpl;
import com.student.dao.impl.StudentDAOImpl;
import com.student.model.StudentDTO;
import com.student.service.ClassroomService;
import com.student.service.StudentService;
import com.student.service.impl.ClassroomServiceImpl;
import com.student.service.impl.StudentServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.List;

public class StudentRestController extends HttpServlet {
    private final DataSource dataSource = DatabaseConnection.getDataSource();
    private final StudentDAO studentDAO = new StudentDAOImpl(dataSource);
    private final ClassroomDAO classroomDAO = new ClassroomDAOImpl(dataSource);
    private final ClassroomService classroomService = new ClassroomServiceImpl(classroomDAO, studentDAO);
    private final StudentService studentService = new StudentServiceImpl(studentDAO, classroomService);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        List<StudentDTO> studentDTOList = studentService.getStudents();

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        // ghi du lieu vao response body thong qua output stream IO
        objectMapper.writeValue(resp.getOutputStream(), studentDTOList);
    }
}
