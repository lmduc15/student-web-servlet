package com.student.service.impl;

import com.student.constant.StudentManagementConstant;
import com.student.model.ClassroomDTO;
import com.student.model.StudentDTO;
import com.student.service.ClassroomService;

import java.util.List;
import java.util.Optional;

public class ClassroomServiceImpl implements ClassroomService {

    public ClassroomServiceImpl() {
    }

    @Override
    public Optional<ClassroomDTO> findById(String classroomId) {
        for (ClassroomDTO classroom : StudentManagementConstant.allClasses) {
            if (classroom.getClassId().equals(classroomId)) {
                return Optional.of(classroom);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<ClassroomDTO> getClassrooms() {
        // Trước đây: in từng lớp kèm STT. Nay trả về list, JSP tự hiển thị (STT tính trong JSP).
        return StudentManagementConstant.allClasses;
    }

    @Override
    public void addClassroom(String classroomId, String classroomName, Integer quantity) {
        if (findById(classroomId).isPresent()) {
            // TODO: báo lỗi cho Servlet: "Ma lop hoc da ton tai!"
            return;
        }
        // TODO: validate thêm? (mã/tên rỗng, sĩ số <= 0). Bản console để InputValidation lo việc này.
        ClassroomDTO classRoom = new ClassroomDTO(classroomId, classroomName, quantity);
        StudentManagementConstant.allClasses.add(classRoom);
    }

    @Override
    public void updateClassroom(String classroomId, String classroomName, Integer quantity) {
        Optional<ClassroomDTO> classroomOptional = findById(classroomId); // Optional chứa classroomDTO
        if (classroomOptional.isEmpty()) {
            // TODO: báo lỗi cho Servlet: "Ma lop hoc khong ton tai!"
            return;
        }

        ClassroomDTO classroom = classroomOptional.get(); // lấy ra object classroom

        // TODO: sĩ số mới nhỏ hơn số sinh viên hiện có trong lớp thì có hợp lệ không?
        classroom.setClassName(classroomName);
        classroom.setQuantity(quantity);
    }

    @Override
    public void deleteClassroom(String classroomId) {
        Optional<ClassroomDTO> deletedClassroomOptional = findById(classroomId);

        if (deletedClassroomOptional.isEmpty()) {
            // TODO: báo lỗi cho Servlet: "Ma lop hoc khong ton tai!"
            return;
        }

        ClassroomDTO deletedClassroom = deletedClassroomOptional.get();
        List<StudentDTO> studentList = deletedClassroom.getStudents();
        if (!studentList.isEmpty()) {
            // TODO: báo lỗi cho Servlet: "Lop con " + studentList.size() + " sinh vien, khong duoc phep xoa!"
            return;
        }
        StudentManagementConstant.allClasses.remove(deletedClassroom);
    }
}
