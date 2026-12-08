package com.student.exception;

/**
 * Lỗi nghiệp vụ: thao tác hợp lệ về dữ liệu nhưng xung đột với trạng thái hiện tại
 * (ví dụ: xoá lớp đang còn sinh viên).
 *
 * Giống NotFoundException: kế thừa IllegalArgumentException để View Controller không phải sửa;
 * REST Controller catch riêng để trả HTTP 409 Conflict.
 */
public class ConflictException extends IllegalArgumentException {

    public ConflictException(String message) {
        super(message);
    }
}
