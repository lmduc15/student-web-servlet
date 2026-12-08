package com.student.service.impl;

import com.student.dao.ClassroomDAO;
import com.student.dao.StudentDAO;
import com.student.exception.ConflictException;
import com.student.exception.NotFoundException;
import com.student.model.ClassroomDTO;
import com.student.model.StudentDTO;
import com.student.service.ClassroomService;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ClassroomServiceImpl implements ClassroomService {

    private final ClassroomDAO classroomDAO;
    private final StudentDAO studentDAO;

    public ClassroomServiceImpl(ClassroomDAO classroomDAO, StudentDAO studentDAO) {
        this.classroomDAO = classroomDAO;
        this.studentDAO = studentDAO;
    }

    @Override
    // xử lý nghiệp vụ, điều phối DAO, nếu sử dụng DAO ở Servlet thì Servlet sẽ phải biết cách truy vấn, và có thể xử lý cả Exception
    public Optional<ClassroomDTO> findById(Integer classroomId) {
        try {
            return classroomDAO.findById(classroomId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<ClassroomDTO> getClassrooms() {
        try {
            return classroomDAO.findAll();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<StudentDTO> getStudentsInClassroom(Integer classroomId) {
        if (classroomId == null) {
            throw new IllegalArgumentException("Classroom ID khong hop le!");
        }

        try {
            return studentDAO.findByClassroomId(classroomId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public void addClassroom(ClassroomDTO classroomDTO) {
        if (classroomDTO == null
                || classroomDTO.getClassroomName() == null
                || classroomDTO.getClassroomName().isBlank()) {
            throw new IllegalArgumentException("Thong tin lop hoc khong hop le!");
        }

        try {
            classroomDAO.save(classroomDTO);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void updateClassroom(ClassroomDTO classroomDTO) {
        if (classroomDTO == null
                || classroomDTO.getClassroomId() == null
                || classroomDTO.getClassroomName() == null
                || classroomDTO.getClassroomName().isBlank()) {
            throw new IllegalArgumentException("Thong tin lop hoc khong hop le!");
        }

        try {
            Optional<ClassroomDTO> classroomOptional =
                    classroomDAO.findById(classroomDTO.getClassroomId());

            if (classroomOptional.isEmpty()) {
                // NotFoundException: REST Controller trả 404; View Controller vẫn bắt như IllegalArgumentException.
                throw new NotFoundException("Lop hoc khong ton tai!");
            }

            classroomDAO.update(classroomDTO);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteClassroom(Integer classroomId) {
        if (classroomId == null) {
            throw new IllegalArgumentException("Classroom ID khong hop le!");
        }

        try {
            Optional<ClassroomDTO> classroomOptional =
                    classroomDAO.findById(classroomId);

            if (classroomOptional.isEmpty()) {
                // NotFoundException: REST Controller trả 404; View Controller vẫn bắt như IllegalArgumentException.
                throw new NotFoundException("Lop hoc khong ton tai!");
            }

            if (studentDAO.existsByClassroomId(classroomId)) {
                // ConflictException: REST Controller trả 409.
                throw new ConflictException(
                        "Lop hoc dang co sinh vien, khong the xoa!");
            }

            classroomDAO.deleteById(classroomId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
