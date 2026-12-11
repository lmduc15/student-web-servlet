# Database: hướng dẫn cài đặt

Database MySQL 8.4 chạy bằng Docker Compose (`compose.yaml` ở gốc project), tên database
`student_management`, cổng trên máy là **3307**.

| File | Nội dung |
|---|---|
| `schema.sql` | Tạo bảng `classrooms`, `students` (khoá ngoại `classroom_id`) |
| `data.sql` | Dữ liệu mẫu: 3 lớp, 9 sinh viên. **Chỉ chạy một lần** trên database trống |

Tất cả lệnh dưới đây chạy từ **thư mục gốc project**.

## 1. Tạo file `.env`

```bash
cp .env.example .env
```

Mở `.env`, đổi `MYSQL_ROOT_PASSWORD` và `MYSQL_PASSWORD`. Giữ `MYSQL_USER=student_app`.

## 2. Khởi động MySQL

```bash
docker compose up -d
```

Lần đầu MySQL cần khoảng 10–30 giây để khởi tạo. Kiểm tra đã sẵn sàng chưa:

```bash
docker compose logs mysql | grep "ready for connections"
```

## 3. Tạo bảng và dữ liệu mẫu

```bash
set -a; source .env; set +a

docker exec -i student-management-mysql \
  mysql --default-character-set=utf8mb4 -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" student_management \
  < db/schema.sql

docker exec -i student-management-mysql \
  mysql --default-character-set=utf8mb4 -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" student_management \
  < db/data.sql
```

Kiểm tra:

```bash
docker exec -i student-management-mysql \
  mysql --default-character-set=utf8mb4 -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" student_management \
  -e "SELECT * FROM classrooms; SELECT * FROM students;"
```

## 4. Chạy app

```bash
mvn clean compile
mvn compile exec:exec
```

Mở http://localhost:8080/ . Dừng server bằng `Ctrl + C`.

## Làm lại từ đầu

```bash
docker compose down -v   # CẢNH BÁO: xoá toàn bộ dữ liệu trong volume mysql_data
docker compose up -d
```

Sau đó chạy lại bước 3.

## Lỗi thường gặp

| Lỗi | Nguyên nhân |
|---|---|
| `Duplicate entry '1' for key 'classrooms.PRIMARY'` | `data.sql` đã chạy rồi. Không cần chạy lại |
| `Access denied for user 'student_app'` | Chưa chạy `source .env`, hoặc `.env` bị đổi sau khi volume đã được tạo (mật khẩu chỉ được áp dụng lần đầu, muốn đổi phải `down -v`) |
| Tiếng Việt hiển thị sai trên trình duyệt | Thiếu `--default-character-set=utf8mb4` khi chạy script |
