<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Sinh viên trong lớp</title>
</head>
<body>
<h1>Sinh viên trong lớp <c:out value="${classroom.className}"/></h1>

<%-- "classroom" và "students" do ClassroomViewController.showDetail() setAttribute.
     students.size(): EL (từ bản 2.2) cho phép gọi method của object, ở đây là List.size().
     Hiển thị giống bản console: "3/40 sinh viên". --%>
<p>Sĩ số: ${students.size()}/${classroom.quantity} sinh viên</p>

<c:choose>
    <c:when test="${empty students}">
        <p>Lớp chưa có sinh viên nào.</p>
    </c:when>

    <c:otherwise>
        <table border="1" cellpadding="8" cellspacing="0">
            <thead>
            <tr>
                <th>Mã sinh viên</th>
                <th>Họ tên</th>
                <th>Tuổi</th>
            </tr>
            </thead>

            <tbody>
            <c:forEach var="student" items="${students}">
                <tr>
                    <td>${student.studentId}</td>
                    <td><c:out value="${student.name}"/></td>
                    <td>${student.age}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>

<p><a href="${pageContext.request.contextPath}/classrooms">Quay lại danh sách lớp</a></p>
</body>
</html>
