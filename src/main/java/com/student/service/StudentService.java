package com.student.service;

import com.student.model.StudentDTO;

import java.util.List;
import java.util.Optional;

/**
 * Business logic cho sinh viên. Không phụ thuộc vào HTTP hay JSP.
 *
 * Thay đổi so với bản console: input truyền vào qua tham số thay vì Scanner,
 * showStudents() -> getStudents() trả về danh sách.
 */
public interface StudentService {

    Optional<StudentDTO> findById(Integer studentId);

    List<StudentDTO> getStudents();

    // TODO: Giống ClassroomService: chọn cách báo kết quả thành công/thất bại cho Servlet.
    void addStudent(Integer studentId, String name, Integer age, String classroomId);

    void updateStudent(Integer studentId, String newName, Integer newAge, String classroomId);

    void deleteStudent(Integer studentId);
}
