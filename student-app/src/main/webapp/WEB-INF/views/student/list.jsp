<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>

<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<h2>Danh sách sinh viên</h2>

<p>
    <a href="${pageContext.request.contextPath}/students?action=add">
        + Thêm sinh viên
    </a>
</p>

<table border="1" cellpadding="8" cellspacing="0">
    <thead>
    <tr>
        <th>Mã sinh viên</th>
        <th>Họ tên</th>
        <th>Tuổi</th>
        <th>Lớp học</th>
        <th>Thao tác</th>
    </tr>
    </thead>

    <%-- data-api-url: truyền URL API cho assets/js/student.js (file .js không xử lý được EL) --%>
    <tbody id="student-list"
           data-api-url="${pageContext.request.contextPath}/api/students">
    </tbody>
</table>

<script src="${pageContext.request.contextPath}/assets/js/student.js"></script>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
