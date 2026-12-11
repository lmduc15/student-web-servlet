package com.student.service;

import com.student.model.ClassroomDTO;

import java.util.List;
import java.util.Optional;

/**
 * Business logic cho lớp học. Không phụ thuộc vào HTTP hay JSP.
 *
 * Thay đổi so với bản console:
 * - Input trước đây đọc bằng Scanner bên trong method, nay được truyền vào qua tham số
 *   (Servlet sẽ đọc từ request rồi truyền vào).
 * - showClassrooms() (in ra console) -> getClassrooms() (trả về danh sách cho Servlet đưa sang JSP).
 * - Bỏ showStudentInClass(): Servlet dùng findById() rồi classroom.getStudents() là đủ.
 */
public interface ClassroomService {

    /**
     * Tìm một lớp học theo id.
     *
     * @param classroomId id của lớp cần tìm
     * @return {@code Optional} chứa lớp nếu tìm thấy, {@code Optional.empty()} nếu không có
     * @throws RuntimeException nếu truy vấn database lỗi (bọc {@code SQLException})
     */
    Optional<ClassroomDTO> findById(Integer classroomId);

    /**
     * Lấy toàn bộ lớp học.
     *
     * @return danh sách lớp học, rỗng nếu chưa có lớp nào
     * @throws RuntimeException nếu truy vấn database lỗi (bọc {@code SQLException})
     */
    List<ClassroomDTO> getClassrooms();

    // TODO: Các method dưới đang trả về void, nên Servlet không biết thao tác thành công hay thất bại
    //   (trùng mã, không tìm thấy, lớp còn sinh viên...). Hãy chọn một cách báo kết quả, ví dụ:
    //   trả về boolean, trả về String thông báo lỗi, hay throw exception? Mỗi cách có ưu/nhược gì?

    /**
     * Thêm một lớp học mới.
     *
     * @param classroomDTO thông tin lớp cần thêm, {@code className} không được rỗng
     * @throws IllegalArgumentException nếu {@code classroomDTO} null hoặc tên lớp rỗng
     * @throws RuntimeException nếu lưu vào database lỗi (bọc {@code SQLException})
     */
    void addClassroom(ClassroomDTO classroomDTO);

    /**
     * Cập nhật thông tin một lớp học đã có.
     *
     * @param classroomDTO thông tin mới, phải có {@code classroomId} và {@code className} không rỗng
     * @throws IllegalArgumentException nếu dữ liệu không hợp lệ hoặc lớp không tồn tại
     * @throws RuntimeException nếu truy vấn/cập nhật database lỗi (bọc {@code SQLException})
     */
    void updateClassroom(ClassroomDTO classroomDTO);

    /**
     * Xoá một lớp học. Chỉ xoá được khi lớp không còn sinh viên.
     *
     * @param classroomId id của lớp cần xoá
     * @throws IllegalArgumentException nếu id null, lớp không tồn tại hoặc lớp còn sinh viên
     * @throws RuntimeException nếu truy vấn/xoá database lỗi (bọc {@code SQLException})
     */
    void deleteClassroom(Integer classroomId);
}
