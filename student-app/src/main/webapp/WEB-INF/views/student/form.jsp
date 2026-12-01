<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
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

<form action="${pageContext.request.contextPath}/students" method="post">

    <input type="hidden" name="action" value="add">

    <div>
        <label for="studentId">Mã sinh viên:</label>
        <input type="number" id="studentId" name="studentId" required>
    </div>

    <div>
        <label for="name">Họ tên:</label>
        <input type="text" id="name" name="name" required>
    </div>

    <div>
        <label for="age">Tuổi:</label>
        <input type="number" id="age" name="age" min="1" required>
    </div>

    <div>
        <label for="classroomId">Lớp học:</label>
        <select id="classroomId" name="classroomId" required>
            <option value="">-- Chọn lớp học --</option>

            <c:forEach var="classroom" items="${classrooms}">
                <option value="${classroom.classroomId}">
                    ${classroom.className}
                </option>
            </c:forEach>

        </select>
    </div>

    <button type="submit">Thêm sinh viên</button>

</form>

<p><a href="${pageContext.request.contextPath}/students">Quay lại danh sách</a></p>
</body>
</html>
