<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Thông tin lớp học</title>
</head>
<body>

<%-- Form dùng chung cho Thêm và Sửa.
     Phân biệt bằng classroom.classroomId chứ KHÔNG bằng "classroom != null":
     khi Thêm bị lỗi, Controller vẫn gửi lại "classroom" (để giữ dữ liệu đã nhập) nhưng id = null.
     Biến isEdit được tính một lần ở đây rồi dùng lại bên dưới. --%>
<c:set var="isEdit" value="${not empty classroom.classroomId}"/>

<c:choose>
    <c:when test="${isEdit}">
        <h1>Sửa lớp học</h1>
    </c:when>
    <c:otherwise>
        <h1>Thêm lớp học</h1>
    </c:otherwise>
</c:choose>

<%-- "error" là request attribute do Controller gửi khi validate thất bại. --%>
<c:if test="${not empty requestScope.error}">
    <p style="color: red;"><c:out value="${requestScope.error}"/></p>
</c:if>

<form action="${pageContext.request.contextPath}/classrooms" method="post">

    <input type="hidden" name="action" value="${isEdit ? 'edit' : 'add'}">

    <%-- Mã lớp do MySQL tự tăng: khi Thêm thì không có ô nhập;
         khi Sửa thì gửi kèm dạng hidden để Controller biết sửa lớp nào. --%>
    <c:if test="${isEdit}">
        <div>
            Mã lớp: ${classroom.classroomId}
            <input type="hidden" name="classroomId" value="${classroom.classroomId}">
        </div>
    </c:if>

    <div>
        <label for="classroomName">Tên lớp:</label>
        <input
            type="text"
            id="classroomName"
            name="classroomName"
            value="<c:out value='${classroom.className}'/>"
            required
        >
    </div>

    <div>
        <label for="quantity">Sĩ số tối đa:</label>
        <input
            type="number"
            id="quantity"
            name="quantity"
            value="${classroom.quantity}"
            min="1"
            required
        >
    </div>

    <button type="submit">
        <c:choose>
            <c:when test="${isEdit}">
                Cập nhật
            </c:when>
            <c:otherwise>
                Thêm lớp học
            </c:otherwise>
        </c:choose>
    </button>

</form>

<p><a href="${pageContext.request.contextPath}/classrooms">Quay lại danh sách</a></p>
</body>
</html>
