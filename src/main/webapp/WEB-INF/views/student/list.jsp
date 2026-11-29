<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%-- TODO: Khai báo taglib JSTL core khi cần dùng <c:forEach>, <c:if> (uri: jakarta.tags.core) --%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Danh sách sinh viên</title>
</head>
<body>
<h1>Danh sách sinh viên</h1>
<p><a href="${pageContext.request.contextPath}/">Trang chủ</a></p>

<%-- TODO: Hiển thị thông báo thành công/lỗi (nếu có) do Servlet gửi sang --%>
<%-- TODO: Link tới form thêm sinh viên --%>

<%-- TODO: Bảng danh sách sinh viên: Mã, Tên, Tuổi, Lớp, Thao tác (Sửa / Xoá) --%>
<%-- TODO: Trường hợp danh sách rỗng thì hiển thị gì? --%>
<%-- TODO: Nút Xoá nên gửi bằng GET hay POST? Vì sao? --%>
</body>
</html>
