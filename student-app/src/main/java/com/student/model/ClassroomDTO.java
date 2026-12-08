package com.student.model;

public class ClassroomDTO {
    // Không giữ danh sách sinh viên trong lớp: quan hệ lớp - sinh viên nằm ở cột students.classroom_id
    // trong DB. Cần sinh viên của một lớp thì gọi ClassroomService.getStudentsInClassroom().
    private Integer classroomId;
    private String classroomName;
    private Integer quantity;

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

    public String getClassroomName() {
        return classroomName;
    }

    public void setClassroomName(String classroomName) {
        this.classroomName = classroomName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "Id: " + classroomId + ", Tên: " + classroomName + ", Sĩ số: " + quantity;
    }
}
