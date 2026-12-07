package com.student.service;

import com.student.model.ClassroomDTO;
import com.student.model.StudentDTO;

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

    Optional<ClassroomDTO> findById(Integer classroomId);

    List<ClassroomDTO> getClassrooms();

    // Ghi chú: comment đầu file nói "dùng findById() rồi getStudents()" — đúng với bản in-memory.
    // Khi chuyển sang DB, ClassroomDAO chỉ đọc bảng classrooms nên getStudents() luôn rỗng;
    // vì vậy cần method riêng truy vấn bảng students theo classroom_id.
    List<StudentDTO> getStudentsInClassroom(Integer classroomId);

    // TODO: Các method dưới đang trả về void, nên Servlet không biết thao tác thành công hay thất bại
    //   (trùng mã, không tìm thấy, lớp còn sinh viên...). Hãy chọn một cách báo kết quả, ví dụ:
    //   trả về boolean, trả về String thông báo lỗi, hay throw exception? Mỗi cách có ưu/nhược gì?
    void addClassroom(ClassroomDTO classroomDTO);

    void updateClassroom(ClassroomDTO classroomDTO);

    void deleteClassroom(Integer classroomId);
}
