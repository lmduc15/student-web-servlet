package com.student.controller.rest.dto;

import com.student.model.StudentDTO;

/**
 * Dữ liệu JSON trả về cho một sinh viên:
 *   { "studentId": 1, "name": "An", "age": 20,
 *     "classroom": { "classroomId": 1, "classroomName": "Java Backend" } }
 *
 * Dùng ở bước ① cho GET /api/classrooms/{id}/students; bước ③ (/api/students) dùng lại.
 */
public record StudentResponse(Integer studentId, String name, Integer age, ClassroomSummary classroom) {

    public static StudentResponse from(StudentDTO student) {
        return new StudentResponse(
                student.getStudentId(),
                student.getName(),
                student.getAge(),
                ClassroomSummary.from(student.getClassroom())
        );
    }
}
