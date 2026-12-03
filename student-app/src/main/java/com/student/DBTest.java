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

        testClassroomDAO(classroomDAO);
        // testStudentDAO(studentDAO); // Lưu ý: insert thêm dữ liệu và cần student id 3 tồn tại
    }

    private static void testStudentDAO(StudentDAO studentDAO) throws SQLException {
        System.out.println("StudentDTO: " + studentDAO.findById(1).orElse(null));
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

    private static void testClassroomDAO(ClassroomDAO classroomDAO) throws SQLException {
        ClassroomDTO newClass = new ClassroomDTO(null, "Lop Test", 40);
        classroomDAO.save(newClass);
        System.out.println("save(): " + newClass);            // id phải khác null
        newClass.setQuantity(45);
        classroomDAO.update(newClass);
        System.out.println("update(): " + classroomDAO.findById(newClass.getClassroomId()));
        System.out.println("findAll(): " + classroomDAO.findAll());
        classroomDAO.deleteById(newClass.getClassroomId());
        System.out.println("delete(): " + classroomDAO.findById(newClass.getClassroomId())); // Optional.empty

        // check xoá lớp đang có sinh viên: khoá ngoại fk_student_classroom phải chặn lại
        try {
            classroomDAO.deleteById(1);
            System.out.println("deleteById(1): KHÔNG bị chặn (sai mong đợi)");
        } catch (SQLException e) {
            System.out.println("deleteById(1) bị chặn: SQLState=" + e.getSQLState()
                    + ", errorCode=" + e.getErrorCode() + ", message=" + e.getMessage());
        }
    }
}
