-- =====================================================================
-- data.sql: dữ liệu mẫu cho database student_management
--
-- Chạy SAU schema.sql, CHỈ MỘT LẦN trên database trống.
-- Các bản ghi có id cố định: nếu chạy lại, MySQL báo lỗi trùng khoá chính
-- (Duplicate entry) và dừng, không thêm dữ liệu trùng.
-- =====================================================================

SET NAMES utf8mb4;

-- Lớp học (quantity = sĩ số tối đa)
INSERT INTO classrooms (classroom_id, classroom_name, quantity) VALUES
    (1, 'Java Backend',      40),
    (2, 'Frontend ReactJS',  30),
    (3, 'Kiểm thử phần mềm', 25);

-- Sinh viên (classroom_id phải là lớp đã có ở trên)
INSERT INTO students (student_id, name, age, classroom_id) VALUES
    (1, 'Nguyễn Văn An',     20, 1),
    (2, 'Trần Thị Bích',     21, 1),
    (3, 'Lê Hoàng Cường',    22, 1),
    (4, 'Phạm Thị Dung',     20, 1),
    (5, 'Hoàng Minh Đức',    23, 2),
    (6, 'Vũ Thị Hồng',       21, 2),
    (7, 'Đặng Quốc Huy',     24, 2),
    (8, 'Bùi Thị Lan',       19, 3),
    (9, 'Đỗ Thành Nam',      22, 3);
