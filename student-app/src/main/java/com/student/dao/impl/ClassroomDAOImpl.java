package com.student.dao.impl;

import com.student.dao.ClassroomDAO;
import com.student.model.ClassroomDTO;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClassroomDAOImpl implements ClassroomDAO {
    private final DataSource dataSource;

    public ClassroomDAOImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<ClassroomDTO> findById(Integer classroomId) throws SQLException {
        String sql = "SELECT * FROM classrooms WHERE classroom_id = ?";

        try (Connection connection = dataSource.getConnection();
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

    @Override
    public List<ClassroomDTO> findAll() throws SQLException {
        List<ClassroomDTO> classroomDTOList = new ArrayList<>();
        String sql = "SELECT * FROM classrooms";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Integer id = rs.getInt("classroom_id");
                String classroomName = rs.getString("classroom_name");
                Integer quantity = rs.getInt("quantity");

                classroomDTOList.add(new ClassroomDTO(id, classroomName, quantity));
            }
        }

        return classroomDTOList;
    }

    @Override
    public void save(ClassroomDTO classroomDTO) throws SQLException {
        String sql = "INSERT INTO classrooms (classroom_name, quantity) VALUES (?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, classroomDTO.getClassroomName());
            ps.setInt(2, classroomDTO.getQuantity());

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        classroomDTO.setClassroomId(rs.getInt(1));
                    }
                }
            }
        }
    }

    @Override
    public void update(ClassroomDTO classroomDTO) throws SQLException {
        String sql = """
                UPDATE classrooms
                SET classroom_name = ?, quantity = ?
                WHERE classroom_id = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, classroomDTO.getClassroomName());
            ps.setInt(2, classroomDTO.getQuantity());
            ps.setInt(3, classroomDTO.getClassroomId());

            ps.executeUpdate();
        }
    }

    @Override
    public void deleteById(Integer classroomId) throws SQLException {
        String sql = "DELETE FROM classrooms WHERE classroom_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, classroomId);

            ps.executeUpdate();
        }
    }
}
