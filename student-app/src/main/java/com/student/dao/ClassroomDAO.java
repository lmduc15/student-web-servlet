package com.student.dao;

import com.student.model.ClassroomDTO;

import java.sql.SQLException;
import java.util.Optional;

public interface ClassroomDAO {
    Optional<ClassroomDTO> findById(Integer classroomId) throws SQLException;
}
