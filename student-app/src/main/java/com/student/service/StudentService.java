package com.student.service;

import com.student.model.StudentDTO;

import java.util.List;
import java.util.Optional;

/**
 * Business logic cho sinh viên. Không phụ thuộc vào HTTP hay JSP.
 *
 * Thay đổi so với bản console: input truyền vào qua tham số thay vì Scanner,
 * showStudents() -> getStudents() trả về danh sách.
 */
public interface StudentService {

    /**
     * Tìm một sinh viên theo id.
     *
     * @param studentId id của sinh viên cần tìm
     * @return {@code Optional} chứa sinh viên nếu tìm thấy, {@code Optional.empty()} nếu không có
     * @throws RuntimeException nếu truy vấn database lỗi (bọc {@code SQLException})
     */
    Optional<StudentDTO> findById(Integer studentId);

    /**
     * Lấy toàn bộ sinh viên.
     *
     * @return danh sách sinh viên, rỗng nếu chưa có sinh viên nào
     * @throws RuntimeException nếu truy vấn database lỗi (bọc {@code SQLException})
     */
    List<StudentDTO> getStudents();

    // TODO: Giống ClassroomService: chọn cách báo kết quả thành công/thất bại cho Servlet.

    /**
     * Thêm một sinh viên mới vào một lớp đã có.
     *
     * @param studentDTO thông tin sinh viên, phải có {@code classroom} trỏ tới lớp đang tồn tại
     * @return chính {@code studentDTO} đã truyền vào, sau khi lưu
     * @throws IllegalArgumentException nếu {@code studentDTO} hoặc {@code classroom} null,
     *                                  hoặc lớp không tồn tại
     * @throws RuntimeException nếu lưu vào database lỗi (bọc {@code SQLException})
     */
    StudentDTO addStudent(StudentDTO studentDTO);

    /**
     * Cập nhật thông tin một sinh viên đã có, có thể chuyển sang lớp khác.
     *
     * @param studentDTO thông tin mới, phải có {@code studentId} và {@code classroom.classroomId}
     * @throws IllegalArgumentException nếu thiếu id, sinh viên không tồn tại hoặc lớp mới không tồn tại
     * @throws RuntimeException nếu truy vấn/cập nhật database lỗi (bọc {@code SQLException})
     */
    void updateStudent(StudentDTO studentDTO);

    /**
     * Xoá một sinh viên.
     *
     * @param studentId id của sinh viên cần xoá
     * @throws IllegalArgumentException nếu sinh viên không tồn tại
     * @throws RuntimeException nếu truy vấn/xoá database lỗi (bọc {@code SQLException})
     */
    void deleteStudent(Integer studentId);
}
