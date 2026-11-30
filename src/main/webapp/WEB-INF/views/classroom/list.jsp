<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Danh sách lớp học</title>
</head>
<body>
<h1>Danh sách lớp học</h1>
<p><a href="${pageContext.request.contextPath}/">Trang chủ</a></p>

<%-- TODO: Hiển thị thông báo thành công/lỗi (ví dụ: "lớp còn sinh viên, không được xoá").
           Chờ service có cách báo kết quả về Servlet. --%>

<p><a href="${pageContext.request.contextPath}/classrooms?action=add">Thêm lớp học</a></p>

<c:choose>
    <c:when test="${empty classrooms}">
        <p>Chưa có lớp học nào.</p>
    </c:when>
    <c:otherwise>
        <table border="1">
            <tr>
                <th>STT</th>
                <th>Mã lớp</th>
                <th>Tên lớp</th>
                <th>Sĩ số</th>
                <th>Thao tác</th>
            </tr>
            <%-- classrooms do ClassroomServlet setAttribute; status.count là STT bắt đầu từ 1 --%>
            <c:forEach var="classroom" items="${classrooms}" varStatus="status">
                <tr>
                    <td>${status.count}</td>
                    <td>${classroom.classroomId}</td>
                    <td>${classroom.className}</td>
                    <td>${classroom.students.size()}/${classroom.quantity}</td>
                    <td>
                        <a href="${pageContext.request.contextPath}/classrooms?action=detail&classroomId=${classroom.classroomId}">Xem sinh viên</a>
                        <a href="${pageContext.request.contextPath}/classrooms?action=edit&classroomId=${classroom.classroomId}">Sửa</a>
                        <%-- Xoá làm thay đổi dữ liệu nên gửi bằng POST, không dùng link GET --%>
                        <form method="post" action="${pageContext.request.contextPath}/classrooms" style="display:inline">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="classroomId" value="${classroom.classroomId}">
                            <button type="submit">Xoá</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>
</body>
</html>
