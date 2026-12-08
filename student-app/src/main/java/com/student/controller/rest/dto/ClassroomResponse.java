package com.student.controller.rest.dto;

import com.student.model.ClassroomDTO;

/**
 * Dữ liệu JSON trả về cho một lớp:  { "classroomId": 1, "classroomName": "Java Backend", "quantity": 30 }
 *
 * Vì sao không trả thẳng ClassroomDTO? JSON là "hợp đồng" với JavaScript. Tách riêng thì sửa DTO nội bộ
 * (thêm field, đổi tên...) không làm JS bị hỏng theo; và JSON chỉ chứa đúng những gì JS cần.
 *
 * record (Java 16+): class chỉ chứa dữ liệu. Java tự sinh constructor, getter (classroomId(), ...),
 * equals/hashCode/toString. Jackson đọc các thành phần record để tạo tên field JSON.
 */
public record ClassroomResponse(Integer classroomId, String classroomName, Integer quantity) {

    /** Chuyển DTO nội bộ -> dữ liệu JSON. Đặt ở đây để Controller chỉ cần gọi ClassroomResponse.from(dto). */
    public static ClassroomResponse from(ClassroomDTO classroom) {
        return new ClassroomResponse(
                classroom.getClassroomId(),
                classroom.getClassroomName(),
                classroom.getQuantity()
        );
    }
}
