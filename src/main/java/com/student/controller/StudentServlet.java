package com.student.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Controller cho sinh viên, map tại /students (xem web.xml).
 */
public class StudentServlet extends HttpServlet {

    // TODO: Servlet cần dùng StudentService và ClassroomService (ví dụ: lấy danh sách lớp cho form).
    //       Khai báo ở đâu? Lưu ý Tomcat chỉ tạo MỘT instance Servlet cho mọi request.

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // TODO: Xử lý các trang chỉ đọc/hiển thị: danh sách sinh viên, form thêm, form sửa.
        //       Làm sao phân biệt người dùng muốn trang nào? (gợi ý: request parameter)
        // TODO: Lấy dữ liệu từ service (getStudents, findById, classroomService.getClassrooms cho dropdown),
        //       setAttribute rồi forward tới /WEB-INF/views/student/...
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // TODO: Xử lý thao tác làm thay đổi dữ liệu: thêm, sửa, xoá.
        // TODO: Đọc parameter (luôn là String) -> chuyển kiểu -> gọi addStudent/updateStudent/deleteStudent.
        //       Nhập "abc" vào ô tuổi thì sao? (Bản console có InputValidation.readInt, web thì chưa có.)
        // TODO: Sau khi POST thành công nên forward hay redirect? Thử F5 sau khi thêm để thấy khác biệt.
    }
}
