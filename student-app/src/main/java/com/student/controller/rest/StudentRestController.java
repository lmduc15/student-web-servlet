package com.student.controller.rest;

import com.student.model.StudentDTO;
import com.student.service.StudentService;
import com.student.service.impl.StudentServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class StudentRestController extends HttpServlet {
    private final StudentService studentService = new StudentServiceImpl();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String pathInfo = req.getPathInfo();

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        // GET /api/students
        if (pathInfo == null || pathInfo.equals("/")) {

            List<StudentDTO> studentDTOList = studentService.getStudents();

            resp.setStatus(HttpServletResponse.SC_OK);
            objectMapper.writeValue(resp.getOutputStream(), studentDTOList);
        } else {
            // GET /api/students/{id}

            try {
                // Lấy ID từ URL
                Integer studentId = Integer.valueOf(pathInfo.substring(1));

                Optional<StudentDTO> studentOptional = studentService.findById(studentId);

                if (studentOptional.isPresent()) {
                    resp.setStatus(HttpServletResponse.SC_OK);
                    objectMapper.writeValue(resp.getOutputStream(), studentOptional.get());
                } else {
                    // Không tìm thấy sinh viên
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Student not found");
                }

            } catch (NumberFormatException e) {
                // ID không hợp lệ
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid student ID");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        try {
            StudentDTO student = objectMapper.readValue(req.getInputStream(), StudentDTO.class);

            studentService.addStudent(student);
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.setStatus(HttpServletResponse.SC_CREATED);

            objectMapper.writeValue(resp.getOutputStream(), student);
        } catch (JacksonException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }

    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // PUT api/students/{id}
        String pathInfo = req.getPathInfo(); // lấy /{id}

        try {
            StudentDTO studentDTO = objectMapper.readValue(req.getInputStream(), StudentDTO.class);
            studentDTO.setStudentId(Integer.valueOf(pathInfo.substring(1)));
            studentService.updateStudent(studentDTO);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid student ID");
        }

    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String pathInfo = req.getPathInfo();

        try {
            Integer studentId = Integer.valueOf(pathInfo.substring(1));
            studentService.deleteStudent(studentId);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid student ID");
        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }
}
