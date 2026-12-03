package com.student.model;

import java.util.ArrayList;
import java.util.List;

public class ClassroomDTO {
    // TODO (convention): field là classroomId nhưng getter là getClassroomIdId().
    //   Trong JSP, EL tìm theo tên getter: ${classroom.classId} chạy, ${classroom.classroomId} thì KHÔNG.
    //   Cân nhắc đổi thành getClassroomId()/getClassroomName() cho khớp field (nhớ sửa chỗ gọi).
    private Integer classroomId;
    private String classroomName;
    private Integer quantity;
    private final List<StudentDTO> students = new ArrayList<>();

    public ClassroomDTO() {
    }

    public ClassroomDTO(Integer classroomId, String classroomName, Integer quantity) {
        this.classroomId = classroomId;
        this.classroomName = classroomName;
        this.quantity = quantity;
    }

    public Integer getClassroomId() {
        return classroomId;
    }

    public void setClassroomId(Integer classroomId) {
        this.classroomId = classroomId;
    }

    public String getClassName() {
        return classroomName;
    }

    public void setClassName(String classroomName) {
        this.classroomName = classroomName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void addStudent(StudentDTO student) {
        students.add(student);
    }

    public void removeStudent(StudentDTO student) {
        students.remove(student);
    }

    public List<StudentDTO> getStudents() {
        return students;
    }

    @Override
    public String toString() {
        return "Id: " + classroomId + ", Tên: " + classroomName + ", Sĩ số: " + quantity;
    }
}
