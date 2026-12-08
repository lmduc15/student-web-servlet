package com.student.exception;

/**
 * Lỗi nghiệp vụ: dữ liệu cần thao tác không tồn tại (ví dụ: sửa/xoá lớp có id không có trong DB).
 *
 * Kế thừa IllegalArgumentException (không phải RuntimeException trực tiếp) để code cũ vẫn chạy:
 *   - View Controller đang catch (IllegalArgumentException e) -> vẫn bắt được lỗi này, không phải sửa.
 *   - REST Controller catch riêng NotFoundException -> trả HTTP 404.
 *
 *   RuntimeException
 *    └── IllegalArgumentException     (lỗi dữ liệu không hợp lệ -> 400)
 *         ├── NotFoundException       (không tồn tại            -> 404)
 *         └── ConflictException       (xung đột trạng thái      -> 409)
 *
 * Service chỉ ném exception, KHÔNG biết gì về HTTP status: việc đổi exception -> 404 là của Controller.
 */
public class NotFoundException extends IllegalArgumentException {

    public NotFoundException(String message) {
        super(message);
    }
}
