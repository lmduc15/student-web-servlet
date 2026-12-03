package com.student;

import com.student.dao.ClassroomDAO;
import com.student.dao.StudentDAO;
import com.student.dao.impl.ClassroomDAOImpl;
import com.student.dao.impl.StudentDAOImpl;
import com.student.model.ClassroomDTO;
import com.student.model.StudentDTO;

import java.sql.SQLException;

public class DBTest {
    public static void main(String[] args) throws SQLException {
        ClassroomDAO classroomDAO = new ClassroomDAOImpl();
        StudentDAO studentDAO = new StudentDAOImpl(classroomDAO);
        System.out.println("SxtudentDTO: " + studentDAO.findById(1).orElse(null));
        System.out.println("StudentDAO findAll(): "+ studentDAO.findAll());
        ClassroomDTO classroomDTO = new ClassroomDTO(1, "Lop1", 30);
        StudentDTO studentDTO = new StudentDTO(22, "Duc", 22, classroomDTO);
        studentDAO.save(studentDTO);
        System.out.println("StudentDAO save(): " + studentDTO);

        // check update()
        StudentDTO student = studentDAO.findById(3).orElseThrow();

        student.setName("Duc Updated");
        student.setAge(23);

        studentDAO.update(student);

        System.out.println("After update: " +
                studentDAO.findById(3).orElseThrow());

        // check delete
        studentDAO.deleteById(3);

        System.out.println("After delete: " +
                studentDAO.findById(3));
    }
}
