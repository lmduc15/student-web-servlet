<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Layout chung: xem WEB-INF/views/layout/. pageTitle dùng cho thẻ <title> trong header.jsp --%>
<c:set var="pageTitle" value="Quản lý sinh viên"/>
<%@ include file="/WEB-INF/views/layout/header.jsp" %>
<%@ include file="/WEB-INF/views/layout/navbar.jsp" %>
<h1>Hệ thống quản lý sinh viên</h1>
<ul>
    <li><a href="students">Quản lý sinh viên</a></li>
    <li><a href="classrooms">Quản lý lớp học</a></li>
</ul>
<%@ include file="/WEB-INF/views/layout/footer.jsp" %>
