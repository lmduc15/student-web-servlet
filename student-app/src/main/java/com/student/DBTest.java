
package com.student;

import com.student.config.DatabaseConnection;
import com.student.dao.ClassroomDAO;
import com.student.dao.StudentDAO;
import com.student.dao.impl.ClassroomDAOImpl;
import com.student.dao.impl.StudentDAOImpl;
import com.student.model.ClassroomDTO;
import com.student.model.StudentDTO;
import com.student.service.ClassroomService;
import com.student.service.StudentService;
import com.student.service.impl.ClassroomServiceImpl;
import com.student.service.impl.StudentServiceImpl;

import javax.sql.DataSource;
import java.sql.SQLException;

public class DBTest {

    public static void main(String[] args) {

        DatabaseConnection.initialize();

        try {
            DataSource dataSource = DatabaseConnection.getDataSource();

            ClassroomDAO classroomDAO = new ClassroomDAOImpl(dataSource);
            StudentDAO studentDAO = new StudentDAOImpl(dataSource);

//            ClassroomService classroomService =
//                    new ClassroomServiceImpl(classroomDAO, studentDAO);
//
//            StudentService studentService =
//                    new StudentServiceImpl(studentDAO, classroomService);

//            testUpdateStudentNotFound(studentService);
//            testDeleteClassroomWithStudents(classroomService);
//            testDeleteStudentNotFound(studentService);
        } finally {
            DatabaseConnection.close();
        }
    }

    private static void testStudentDAO(StudentDAO studentDAO)
            throws SQLException {

        System.out.println("StudentDTO: "
                + studentDAO.findById(1).orElse(null));

        System.out.println("StudentDAO findAll(): "
                + studentDAO.findAll());

        ClassroomDTO classroomDTO =
                new ClassroomDTO(1, "Lop1", 30);

        StudentDTO studentDTO =
                new StudentDTO(22, "Duc", 22, classroomDTO);

        studentDAO.save(studentDTO);

        System.out.println("StudentDAO save(): " + studentDTO);

        // Check update()
        StudentDTO student =
                studentDAO.findById(3).orElseThrow();

        student.setName("Duc Updated");
        student.setAge(23);

        studentDAO.update(student);

        System.out.println("After update: "
                + studentDAO.findById(3).orElseThrow());

        // Check delete
        studentDAO.deleteById(3);

        System.out.println("After delete: "
                + studentDAO.findById(3));
    }

    private static void testClassroomDAO(ClassroomDAO classroomDAO)
            throws SQLException {

        ClassroomDTO newClass =
                new ClassroomDTO(null, "Lop Test", 40);

        classroomDAO.save(newClass);

        System.out.println("save(): " + newClass);

        newClass.setQuantity(45);
        classroomDAO.update(newClass);

        System.out.println("update(): "
                + classroomDAO.findById(newClass.getClassroomId()));

        System.out.println("findAll(): "
                + classroomDAO.findAll());

        classroomDAO.deleteById(newClass.getClassroomId());

        System.out.println("delete(): "
                + classroomDAO.findById(newClass.getClassroomId()));

        // Check xoá lớp đang có sinh viên
        try {
            classroomDAO.deleteById(1);

            System.out.println(
                    "deleteById(1): KHÔNG bị chặn (sai mong đợi)");

        } catch (SQLException e) {
            System.out.println(
                    "deleteById(1) bị chặn: SQLState="
                            + e.getSQLState()
                            + ", errorCode="
                            + e.getErrorCode()
                            + ", message="
                            + e.getMessage());
        }
    }

    private static void testAddStudentWithInvalidClassroom(
            StudentService studentService) {

        ClassroomDTO classroomDTO =
                new ClassroomDTO(99999, "Class không tồn tại", 30);

        StudentDTO studentDTO =
                new StudentDTO(null, "Test Student", 20, classroomDTO);

        try {
            studentService.addStudent(studentDTO);

            System.out.println("TEST FAILED: Sinh viên vẫn được thêm!");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST PASSED: " + e.getMessage());
        }
    }

    private static void testUpdateStudentNotFound(
            StudentService studentService) {

        ClassroomDTO classroomDTO =
                new ClassroomDTO(1, "Java Backend", 30);

        StudentDTO studentDTO =
                new StudentDTO(99999, "Test Student", 20, classroomDTO);

        try {
            studentService.updateStudent(studentDTO);

            System.out.println("TEST FAILED: Sinh vien van duoc cap nhat!");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST PASSED: " + e.getMessage());
        }
    }

    private static void testDeleteClassroomWithStudents(
            ClassroomService classroomService) {

        try {
            classroomService.deleteClassroom(1);

            System.out.println("TEST FAILED: Lop hoc van bi xoa!");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST PASSED: " + e.getMessage());
        }
    }

    private static void testDeleteStudentNotFound(
            StudentService studentService) {

        try {
            studentService.deleteStudent(99999);

            System.out.println("TEST FAILED: Sinh vien van duoc xoa!");

        } catch (IllegalArgumentException e) {
            System.out.println("TEST PASSED: " + e.getMessage());
        }
    }
}
