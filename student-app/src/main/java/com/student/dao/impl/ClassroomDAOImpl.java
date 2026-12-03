package com.student.dao.impl;

import com.student.config.DatabaseConnection;
import com.student.dao.ClassroomDAO;
import com.student.model.ClassroomDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ClassroomDAOImpl implements ClassroomDAO {

    @Override
    public Optional<ClassroomDTO> findById(Integer classroomId) throws SQLException {
        String sql = "SELECT * FROM classrooms WHERE classroom_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, classroomId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Integer id = rs.getInt("classroom_id");
                    String classroomName = rs.getString("classroom_name");
                    Integer quantity = rs.getInt("quantity");

                    return Optional.of(new ClassroomDTO(id, classroomName, quantity));
                }
            }
        }

        return Optional.empty();
    }
}