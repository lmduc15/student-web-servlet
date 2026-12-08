package com.student.controller.rest.dto;

import com.student.model.ClassroomDTO;

/**
 * Bản tóm tắt của lớp, dùng khi lồng trong JSON sinh viên:
 *   { ..., "classroom": { "classroomId": 1, "classroomName": "Java Backend" } }
 *
 * Không cần "quantity" ở đây: JS hiển thị sinh viên chỉ cần biết lớp nào.
 * Muốn đủ thông tin lớp thì gọi GET /api/classrooms/{id}.
 */
public record ClassroomSummary(Integer classroomId, String classroomName) {

    public static ClassroomSummary from(ClassroomDTO classroom) {
        return new ClassroomSummary(classroom.getClassroomId(), classroom.getClassroomName());
    }
}
