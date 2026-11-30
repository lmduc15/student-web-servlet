package com.student.controller;

import com.student.model.ClassroomDTO;
import com.student.service.ClassroomService;
import com.student.service.impl.ClassroomServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Controller cho lớp học, map tại /classrooms (xem web.xml).
 */
public class ClassroomServlet extends HttpServlet {

    private final ClassroomService classroomService = new ClassroomServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action"); // không có action -> trang danh sách

        if ("add".equals(action)) {
            req.getRequestDispatcher("/WEB-INF/views/classroom/form.jsp").forward(req, resp);
            return;
        }

        if ("edit".equals(action) || "detail".equals(action)) {
            Optional<ClassroomDTO> classroomOptional = classroomService.findById(req.getParameter("classroomId")); // Optional chứa lớp cần xem/sửa
            if (classroomOptional.isEmpty()) {
                // TODO: báo lỗi cho JSP: "Ma lop hoc khong ton tai!"
                resp.sendRedirect(req.getContextPath() + "/classrooms");
                return;
            }

            ClassroomDTO classroom = classroomOptional.get(); // lấy ra object classroom
            req.setAttribute("classroom", classroom); // detail.jsp tự lấy classroom.students

            if ("edit".equals(action)) {
                req.getRequestDispatcher("/WEB-INF/views/classroom/form.jsp").forward(req, resp);
            } else {
                req.getRequestDispatcher("/WEB-INF/views/classroom/detail.jsp").forward(req, resp);
            }
            return;
        }

        List<ClassroomDTO> classrooms = classroomService.getClassrooms();
        req.setAttribute("classrooms", classrooms);
        req.getRequestDispatcher("/WEB-INF/views/classroom/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // TODO: Tiếng Việt có dấu khi submit form (tên lớp) đang bị lỗi font. Cần cấu hình encoding cho request.
        String action = req.getParameter("action");

        if ("add".equals(action) || "update".equals(action)) {
            String classroomId = req.getParameter("classroomId");
            String classroomName = req.getParameter("classroomName");
            // TODO: validate: để trống, nhập chữ vào ô sĩ số (NumberFormatException), sĩ số <= 0.
            Integer quantity = Integer.parseInt(req.getParameter("quantity"));

            ClassroomDTO classroomDTO = new ClassroomDTO(classroomId, classroomName, quantity); // object chở dữ liệu từ form

            // TODO: service trả về void nên chưa biết thành công/thất bại để báo cho JSP.
            if ("add".equals(action)) {
                classroomService.addClassroom(classroomDTO);
            } else {
                classroomService.updateClassroom(classroomDTO);
            }
        } else if ("delete".equals(action)) {
            // TODO: service trả về void nên chưa biết xoá được không (lớp còn sinh viên, không tồn tại).
            classroomService.deleteClassroom(req.getParameter("classroomId"));
        }

        // Redirect thay vì forward: F5 sau khi submit không gửi lại form (Post/Redirect/Get).
        resp.sendRedirect(req.getContextPath() + "/classrooms");
    }
}
