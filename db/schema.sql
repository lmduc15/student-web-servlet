-- =====================================================================
-- schema.sql: tạo bảng cho database student_management
--
-- Chạy TRƯỚC data.sql. Xem hướng dẫn trong db/README.md.
-- Dùng CREATE TABLE IF NOT EXISTS: bảng đã có thì bỏ qua, không xoá dữ liệu.
-- =====================================================================

SET NAMES utf8mb4;

-- Bảng lớp học. Tạo trước vì bảng students tham chiếu tới bảng này.
CREATE TABLE IF NOT EXISTS classrooms (
    classroom_id   INT          NOT NULL AUTO_INCREMENT,
    classroom_name VARCHAR(100) NOT NULL,
    quantity       INT          NOT NULL,  -- sĩ số tối đa của lớp
    PRIMARY KEY (classroom_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- Bảng sinh viên. Mỗi sinh viên thuộc đúng một lớp (classroom_id bắt buộc).
CREATE TABLE IF NOT EXISTS students (
    student_id   INT          NOT NULL AUTO_INCREMENT,
    name         VARCHAR(100) NOT NULL,
    age          INT          NOT NULL,
    classroom_id INT          NOT NULL,
    PRIMARY KEY (student_id),
    KEY fk_student_classroom (classroom_id),
    -- Khoá ngoại: không thể thêm sinh viên vào lớp không tồn tại,
    -- và không thể xoá lớp khi lớp còn sinh viên.
    CONSTRAINT fk_student_classroom
        FOREIGN KEY (classroom_id) REFERENCES classrooms (classroom_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;
