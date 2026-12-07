package com.student.dao;

import com.student.model.StudentDTO;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface StudentDAO {
    boolean existsByClassroomId(Integer classroomId) throws SQLException;
    Optional<StudentDTO> findById(Integer studentId) throws SQLException;
    List<StudentDTO> findAll() throws SQLException;
    // Lấy sinh viên thuộc một lớp (dùng cho trang chi tiết lớp). Lớp không có ai -> list rỗng.
    List<StudentDTO> findByClassroomId(Integer classroomId) throws SQLException;
    void save(StudentDTO studentDTO) throws SQLException;
    void update(StudentDTO studentDTO) throws SQLException;
    void deleteById(Integer studentId) throws SQLException;
}
