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

<%-- Thông báo thành công/lỗi ("flash message"): Controller lưu vào SESSION trước khi redirect.
     Hiển thị xong thì c:remove để F5 lại trang không hiện lại thông báo cũ.
     Ghi rõ sessionScope để biết dữ liệu này lấy từ session, không phải request. --%>
<c:if test="${not empty sessionScope.message}">
    <p style="color: green;"><c:out value="${sessionScope.message}"/></p>
    <c:remove var="message" scope="session"/>
</c:if>
<c:if test="${not empty sessionScope.error}">
    <p style="color: red;"><c:out value="${sessionScope.error}"/></p>
    <c:remove var="error" scope="session"/>
</c:if>

<p>
    <a href="${pageContext.request.contextPath}/classrooms?action=add">
        + Thêm lớp học
    </a>
</p>

<%-- "classrooms" do ClassroomViewController.showList() setAttribute. --%>
<c:choose>
    <c:when test="${empty classrooms}">
        <p>Chưa có lớp học nào.</p>
    </c:when>

    <c:otherwise>
        <table border="1" cellpadding="8" cellspacing="0">
            <thead>
            <tr>
                <th>Mã lớp</th>
                <th>Tên lớp</th>
                <th>Sĩ số tối đa</th>
                <th>Thao tác</th>
            </tr>
            </thead>

            <tbody>
            <c:forEach var="classroom" items="${classrooms}">
                <tr>
                    <td>${classroom.classroomId}</td>
                    <%-- EL tìm theo tên getter: getClassName() -> ${classroom.className}.
                         c:out escape HTML, tránh việc tên lớp chứa thẻ <script> bị trình duyệt chạy. --%>
                    <td><c:out value="${classroom.className}"/></td>
                    <td>${classroom.quantity}</td>

                    <td>
                        <a href="${pageContext.request.contextPath}/classrooms?action=detail&id=${classroom.classroomId}">
                            Xem sinh viên
                        </a>
                        |
                        <a href="${pageContext.request.contextPath}/classrooms?action=edit&id=${classroom.classroomId}">
                            Sửa
                        </a>

                        <%-- Xoá dùng POST (không dùng link GET): GET chỉ nên dùng để đọc dữ liệu;
                             link GET có thể bị trình duyệt/bot tự truy cập và xoá nhầm. --%>
                        <form action="${pageContext.request.contextPath}/classrooms"
                              method="post"
                              style="display:inline;">

                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="classroomId"
                                   value="${classroom.classroomId}">

                            <button type="submit"
                                    onclick="return confirm('Bạn có chắc chắn muốn xóa lớp học này?');">
                                Xóa
                            </button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>
</body>
</html>
