package com.student.dao;

import com.student.model.ClassroomDTO;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ClassroomDAO {
    Optional<ClassroomDTO> findById(Integer classroomId) throws SQLException;
    List<ClassroomDTO> findAll() throws SQLException;
    void save(ClassroomDTO classroomDTO) throws SQLException;
    void update(ClassroomDTO classroomDTO) throws SQLException;
    void deleteById(Integer classroomId) throws SQLException;
}
