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

    /**
     * ds;alkd;askd;askda;sdka
     * alskdaksdlaksdjlasjd
     * sdasdalsdasdadald
     * aslaskjdlajdl
     * ad;asdasd;asdk;asdk;ádkasdasd
     * @param studentId
     * @return
     */
    Optional<StudentDTO> findById(Integer studentId);

    List<StudentDTO> getStudents();

    // TODO: Giống ClassroomService: chọn cách báo kết quả thành công/thất bại cho Servlet.
    StudentDTO addStudent(StudentDTO studentDTO);

    void updateStudent(StudentDTO studentDTO);

    void deleteStudent(Integer studentId);
}
