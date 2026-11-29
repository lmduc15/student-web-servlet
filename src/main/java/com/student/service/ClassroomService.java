package com.student.service;

import com.student.model.ClassroomDTO;

import java.util.List;
import java.util.Optional;

/**
 * Business logic cho lớp học. Không phụ thuộc vào HTTP hay JSP.
 *
 * Thay đổi so với bản console:
 * - Input trước đây đọc bằng Scanner bên trong method, nay được truyền vào qua tham số
 *   (Servlet sẽ đọc từ request rồi truyền vào).
 * - showClassrooms() (in ra console) -> getClassrooms() (trả về danh sách cho Servlet đưa sang JSP).
 * - Bỏ showStudentInClass(): Servlet dùng findById() rồi classroom.getStudents() là đủ.
 */
public interface ClassroomService {

    Optional<ClassroomDTO> findById(String classroomId);

    List<ClassroomDTO> getClassrooms();

    // TODO: Các method dưới đang trả về void, nên Servlet không biết thao tác thành công hay thất bại
    //   (trùng mã, không tìm thấy, lớp còn sinh viên...). Hãy chọn một cách báo kết quả, ví dụ:
    //   trả về boolean, trả về String thông báo lỗi, hay throw exception? Mỗi cách có ưu/nhược gì?
    void addClassroom(String classroomId, String classroomName, Integer quantity);

    void updateClassroom(String classroomId, String classroomName, Integer quantity);

    void deleteClassroom(String classroomId);
}
