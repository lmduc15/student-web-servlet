package com.student.service.impl;

import com.student.constant.StudentManagementConstant;
import com.student.model.ClassroomDTO;
import com.student.model.StudentDTO;
import com.student.service.ClassroomService;
import com.student.service.StudentService;

import java.util.List;
import java.util.Optional;

public class StudentServiceImpl implements StudentService {
    // Bản console để default access (không có private). Theo convention, field nên là private.
    private final ClassroomService classroomService = new ClassroomServiceImpl();

    public StudentServiceImpl() {
    }

    @Override
    public Optional<StudentDTO> findById(Integer studentId) {
        for (StudentDTO student : StudentManagementConstant.allStudents) {
            if (student.getStudentId().equals(studentId)) {
                return Optional.of(student);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<StudentDTO> getStudents() {
        return StudentManagementConstant.allStudents;
    }

    @Override
    public void addStudent(StudentDTO studentDTO) {
        if (findById(studentDTO.getStudentId()).isPresent()) {
            // TODO: báo lỗi cho Servlet: "Ma sinh vien da ton tai!"
            return;
        }

        Optional<ClassroomDTO> classroomOptional = classroomService.findById(studentDTO.getClassroom().getClassroomId());
        if (classroomOptional.isEmpty()) {
            // TODO: báo lỗi cho Servlet: "Ma lop khong ton tai"
            return;
        }
        ClassroomDTO classroom = classroomOptional.get();

        // TODO: lớp đã đủ sĩ số (classroom.getStudents().size() >= classroom.getQuantity()) thì sao?

        StudentDTO student = new StudentDTO(studentDTO.getStudentId(), studentDTO.getName(), studentDTO.getAge(), classroom);
        classroom.addStudent(student);

        StudentManagementConstant.allStudents.add(student);
    }

    @Override
    public void updateStudent(StudentDTO studentDTO) {
        Optional<StudentDTO> studentOptional = findById(studentDTO.getStudentId()); // Optional chua obj sinh vien tim duoc

        if (studentOptional.isEmpty()) {
            // TODO: báo lỗi cho Servlet: "Khong ton tai sinh vien voi id " + studentDTO.getStudentId()
            return;
        }

        StudentDTO updatedStudent = studentOptional.get(); // obj sinh vien

        Optional<ClassroomDTO> classroomOptional = classroomService.findById(studentDTO.getClassroom().getClassroomId()); // Optional chua obj lop hoc moi
        if (classroomOptional.isEmpty()) {
            // TODO: báo lỗi cho Servlet: "Ma lop khong ton tai!"
            return;
        }
        updatedStudent.setName(studentDTO.getName());
        updatedStudent.setAge(studentDTO.getAge());
        ClassroomDTO newClassroom = classroomOptional.get(); // obj lop hoc moi
        ClassroomDTO oldClassroom = updatedStudent.getClassroom();

        oldClassroom.removeStudent(updatedStudent);
        newClassroom.addStudent(updatedStudent);
        updatedStudent.setClassroom(newClassroom);
    }

    @Override
    public void deleteStudent(Integer studentId) {
        Optional<StudentDTO> deletedStudentOptional = findById(studentId);

        if (deletedStudentOptional.isEmpty()) {
            // TODO: báo lỗi cho Servlet: "Id cua sinh vien khong ton tai"
            return;
        }

        StudentDTO deletedStudent = deletedStudentOptional.get();
        StudentManagementConstant.allStudents.remove(deletedStudent);
        deletedStudent.getClassroom().removeStudent(deletedStudent); // remove student from List<StudentDTO> students
    }
}
