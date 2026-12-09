package com.student.controller.rest;

import com.student.model.StudentDTO;
import com.student.service.StudentService;
import com.student.service.impl.StudentServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

public class StudentRestController extends HttpServlet {
    private final StudentService studentService = new StudentServiceImpl();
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
