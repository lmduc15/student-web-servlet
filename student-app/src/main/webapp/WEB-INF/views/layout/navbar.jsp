<%@ page pageEncoding="UTF-8" %>
<%-- Layout: thanh điều hướng chung, include ngay sau header.jsp.
     Dùng đường dẫn tuyệt đối có contextPath để link đúng dù trang hiện tại ở URL nào. --%>
<nav>
    <a href="${pageContext.request.contextPath}/">Trang chủ</a> |
    <a href="${pageContext.request.contextPath}/students">Sinh viên</a> |
    <a href="${pageContext.request.contextPath}/classrooms">Lớp học</a>
</nav>
