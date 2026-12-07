package com.student.dao.impl;

import com.student.dao.StudentDAO;
import com.student.model.ClassroomDTO;
import com.student.model.StudentDTO;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDAOImpl implements StudentDAO {
    private final DataSource dataSource;

    public StudentDAOImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public boolean existsByClassroomId(Integer classroomId) throws SQLException {
        String sql = "SELECT EXISTS (SELECT 1 FROM students WHERE classroom_id = ?)";
        try (Connection connection = dataSource.getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, classroomId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean(1);
                }
            }
        }
        return false;
    }

    @Override
    public Optional<StudentDTO> findById(Integer studentId) throws SQLException {
        String sql = """
                SELECT
                    s.student_id,
                    s.name,
                    s.age,
                    c.classroom_id,
                    c.classroom_name,
                    c.quantity
                FROM students s
                INNER JOIN classrooms c
                    ON s.classroom_id = c.classroom_id
                WHERE s.student_id = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ClassroomDTO classroom = new ClassroomDTO(
                            rs.getInt("classroom_id"),
                            rs.getString("classroom_name"),
                            rs.getInt("quantity")
                    );

                    StudentDTO student = new StudentDTO(
                            rs.getInt("student_id"),
                            rs.getString("name"),
                            rs.getInt("age"),
                            classroom
                    );

                    return Optional.of(student);
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public List<StudentDTO> findAll() throws SQLException {
        List<StudentDTO> studentDTOList = new ArrayList<>();

        String sql = """
                SELECT
                    s.student_id,
                    s.name,
                    s.age,
                    c.classroom_id,
                    c.classroom_name,
                    c.quantity
                FROM students s
                INNER JOIN classrooms c
                    ON s.classroom_id = c.classroom_id
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ClassroomDTO classroom = new ClassroomDTO(
                        rs.getInt("classroom_id"),
                        rs.getString("classroom_name"),
                        rs.getInt("quantity")
                );

                StudentDTO student = new StudentDTO(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        classroom
                );

                studentDTOList.add(student);
            }
        }

        return studentDTOList;
    }

    @Override
    public List<StudentDTO> findByClassroomId(Integer classroomId) throws SQLException {
        List<StudentDTO> studentDTOList = new ArrayList<>();

        // Giống findAll() nhưng thêm WHERE lọc theo lớp; giá trị truyền qua dấu ? (không nối chuỗi).
        String sql = """
                SELECT
                    s.student_id,
                    s.name,
                    s.age,
                    c.classroom_id,
                    c.classroom_name,
                    c.quantity
                FROM students s
                INNER JOIN classrooms c
                    ON s.classroom_id = c.classroom_id
                WHERE s.classroom_id = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, classroomId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ClassroomDTO classroom = new ClassroomDTO(
                            rs.getInt("classroom_id"),
                            rs.getString("classroom_name"),
                            rs.getInt("quantity")
                    );

                    StudentDTO student = new StudentDTO(
                            rs.getInt("student_id"),
                            rs.getString("name"),
                            rs.getInt("age"),
                            classroom
                    );

                    studentDTOList.add(student);
                }
            }
        }

        return studentDTOList;
    }

    @Override
    public void save(StudentDTO studentDTO) throws SQLException {
        String sql = "INSERT INTO students (name, age, classroom_id) VALUES (?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, studentDTO.getName());
            ps.setInt(2, studentDTO.getAge());
            ps.setInt(3, studentDTO.getClassroom().getClassroomId());

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        Integer generatedId = rs.getInt(1);
                        studentDTO.setStudentId(generatedId);
                    }
                }
            }
        }
    }

    @Override
    public void update(StudentDTO studentDTO) throws SQLException {
        String sql = """
                UPDATE students
                SET name = ?, age = ?, classroom_id = ?
                WHERE student_id = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, studentDTO.getName());
            ps.setInt(2, studentDTO.getAge());
            ps.setInt(3, studentDTO.getClassroom().getClassroomId());
            ps.setInt(4, studentDTO.getStudentId());

            ps.executeUpdate();
        }
    }

    @Override
    public void deleteById(Integer studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            ps.executeUpdate();
        }
    }
}
