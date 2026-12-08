<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Layout chung: xem WEB-INF/views/layout/. pageTitle dùng cho thẻ <title> trong header.jsp --%>
<c:set var="pageTitle" value="Sinh viên trong lớp"/>
<%@ include file="/WEB-INF/views/layout/header.jsp" %>
<%@ include file="/WEB-INF/views/layout/navbar.jsp" %>
<h1>Sinh viên trong lớp <c:out value="${classroom.classroomName}"/></h1>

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
<%@ include file="/WEB-INF/views/layout/footer.jsp" %>
