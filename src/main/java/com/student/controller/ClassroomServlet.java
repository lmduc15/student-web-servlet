package com.student.controller;

import com.student.service.ClassroomService;
import com.student.service.impl.ClassroomServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Controller cho lớp học, map tại /classrooms (xem web.xml).
 */
public class ClassroomServlet extends HttpServlet {

    // TODO: Khai báo ClassroomService mà Servlet cần dùng.
    ClassroomService classroomService = new ClassroomServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // TODO: Danh sách lớp, form thêm, form sửa, trang chi tiết (sinh viên trong lớp).
        // TODO: Dùng getClassrooms() cho trang danh sách; findById() + getStudents() cho trang chi tiết.
        //       setAttribute rồi forward tới /WEB-INF/views/classroom/...
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // TODO: Thêm, sửa, xoá lớp. Nhớ quy tắc: không xoá lớp còn sinh viên.
    }
}
