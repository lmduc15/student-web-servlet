<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Thông tin sinh viên</title>
</head>
<body>
<%-- TODO: Dùng chung form này cho cả Thêm và Sửa. Tiêu đề, nút bấm, dữ liệu điền sẵn
           thay đổi thế nào giữa 2 trường hợp? --%>
<h1>Thông tin sinh viên</h1>

<%-- TODO: Hiển thị lỗi validate (nếu có) --%>
<%-- TODO: <form method="post"> gồm các trường: mã sinh viên, tên, tuổi, lớp
           (lớp nên là ô nhập text hay dropdown chọn từ danh sách lớp?) --%>
<%-- TODO: Khi sửa, mã sinh viên có được phép đổi không? --%>

<p><a href="${pageContext.request.contextPath}/students">Quay lại danh sách</a></p>
</body>
</html>
