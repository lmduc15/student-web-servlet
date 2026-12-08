<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%-- Layout chung: xem WEB-INF/views/layout/. pageTitle dùng cho thẻ <title> trong header.jsp --%>
<c:set var="pageTitle" value="Thông tin sinh viên"/>
<%@ include file="/WEB-INF/views/layout/header.jsp" %>
<%@ include file="/WEB-INF/views/layout/navbar.jsp" %>

<c:choose>
    <c:when test="${student != null}">
        <h1>Sửa sinh viên</h1>
    </c:when>
    <c:otherwise>
        <h1>Thêm sinh viên</h1>
    </c:otherwise>
</c:choose>

<form action="${pageContext.request.contextPath}/students" method="post">

    <!-- Xác định hành động Add hoặc Edit -->
    <c:choose>
        <c:when test="${student != null}">
            <input type="hidden" name="action" value="edit">
        </c:when>
        <c:otherwise>
            <input type="hidden" name="action" value="add">
        </c:otherwise>
    </c:choose>

    <div>
        <label for="studentId">Mã sinh viên:</label>
        <input
            type="number"
            id="studentId"
            name="studentId"
            value="${student.studentId}"
            required
            <c:if test="${student != null}">readonly</c:if>
        >
    </div>

    <div>
        <label for="name">Họ tên:</label>
        <input
            type="text"
            id="name"
            name="name"
            value="${student.name}"
            required
        >
    </div>

    <div>
        <label for="age">Tuổi:</label>
        <input
            type="number"
            id="age"
            name="age"
            value="${student.age}"
            min="1"
            required
        >
    </div>

    <div>
        <label for="classroomId">Lớp học:</label>
        <select id="classroomId" name="classroomId" required>

            <option value="">-- Chọn lớp học --</option>

            <c:forEach var="classroom" items="${classrooms}">
                <option
                    value="${classroom.classroomId}"
                    ${classroom.classroomId == student.classroom.classroomId ? 'selected' : ''}
                >
                    ${classroom.classroomName}
                </option>
            </c:forEach>

        </select>
    </div>

    <button type="submit">
        <c:choose>
            <c:when test="${student != null}">
                Cập nhật
            </c:when>
            <c:otherwise>
                Thêm sinh viên
            </c:otherwise>
        </c:choose>
    </button>

</form>

<p>
    <a href="${pageContext.request.contextPath}/students">
        Quay lại danh sách
    </a>
</p>

<%@ include file="/WEB-INF/views/layout/footer.jsp" %>
