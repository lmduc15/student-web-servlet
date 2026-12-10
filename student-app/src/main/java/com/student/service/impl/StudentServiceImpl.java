package com.student.service.impl;

import com.student.config.DatabaseConnection;
import com.student.dao.StudentDAO;
import com.student.dao.impl.StudentDAOImpl;
import com.student.model.ClassroomDTO;
import com.student.model.StudentDTO;
import com.student.service.ClassroomService;
import com.student.service.StudentService;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class StudentServiceImpl implements StudentService {
    // Bản console để default access (không có private). Theo convention, field nên là private.
    private final StudentDAO studentDAO;
    private final ClassroomService classroomService ;

    public StudentServiceImpl() {
        DataSource dataSource = DatabaseConnection.getDataSource();
        this.studentDAO = new StudentDAOImpl(dataSource);
        this.classroomService = new ClassroomServiceImpl();
    }

    @Override
    public Optional<StudentDTO> findById(Integer studentId) {
        try {
            return studentDAO.findById(studentId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<StudentDTO> getStudents() {
        try {
            return studentDAO.findAll();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public StudentDTO addStudent(StudentDTO studentDTO) {
        if (studentDTO == null || studentDTO.getClassroom() == null) {
            throw new IllegalArgumentException("Thong tin sinh vien khong hop le!");
        }
        Integer classroomId = studentDTO.getClassroom().getClassroomId();
        Optional<ClassroomDTO> classroomDTOOptional = classroomService.findById(classroomId);
        if (classroomDTOOptional.isEmpty()){
            throw new IllegalArgumentException("Lop hoc khong ton tai !");
        }
        try {
            studentDAO.save(studentDTO);
            return studentDTO;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * card
     * @param studentDTO
     */
    @Override
    public void updateStudent(StudentDTO studentDTO) {
        if (studentDTO == null
                || studentDTO.getStudentId() == null
                || studentDTO.getClassroom() == null
                || studentDTO.getClassroom().getClassroomId() == null) {
            throw new IllegalArgumentException("Thong tin sinh vien khong hop le!");
        }
        try {
            Optional<StudentDTO> studentOptional = studentDAO.findById(studentDTO.getStudentId()); // Optional chua obj sinh vien tim duoc

            if (studentOptional.isEmpty()) {
                throw  new IllegalArgumentException("Sinh vien khong ton tai !");
            }

            Optional<ClassroomDTO> classroomOptional = classroomService.findById(studentDTO.getClassroom().getClassroomId()); // Optional chua obj lop hoc moi

            if (classroomOptional.isEmpty()) {
                throw  new IllegalArgumentException("Lop hoc khong ton tai !");
            }

            studentDAO.update(studentDTO);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public void deleteStudent(Integer studentId) {
        try {
            Optional<StudentDTO> studentDTOOptional = studentDAO.findById(studentId);
            if (studentDTOOptional.isEmpty()) {
                throw new IllegalArgumentException("Sinh vien khong ton tai !");
            }
            studentDAO.deleteById(studentId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
