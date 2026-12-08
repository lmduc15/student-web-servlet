<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%-- Layout chung: xem WEB-INF/views/layout/. pageTitle dùng cho thẻ <title> trong header.jsp --%>
<c:set var="pageTitle" value="Danh sách sinh viên"/>
<%@ include file="/WEB-INF/views/layout/header.jsp" %>
<%@ include file="/WEB-INF/views/layout/navbar.jsp" %>
<h1>Danh sách sinh viên</h1>

<%-- TODO: Hiển thị thông báo thành công/lỗi (nếu có) do Servlet gửi sang --%>
<%-- TODO: Link tới form thêm sinh viên --%>

<%-- TODO: Bảng danh sách sinh viên: Mã, Tên, Tuổi, Lớp, Thao tác (Sửa / Xoá) --%>
<%-- TODO: Trường hợp danh sách rỗng thì hiển thị gì? --%>
<%-- TODO: Nút Xoá nên gửi bằng GET hay POST? Vì sao? --%>
<p>
    <a href="${pageContext.request.contextPath}/students?action=add">
        + Thêm sinh viên
    </a>
</p>

<c:choose>
    <c:when test="${empty list}">
        <p>Chưa có sinh viên nào.</p>
    </c:when>

    <c:otherwise>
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

            <tbody>
            <c:forEach var="student" items="${list}">
                <tr>
                    <td>${student.studentId}</td>
                    <td>${student.name}</td>
                    <td>${student.age}</td>
                    <td>${student.classroom.classroomName}</td>

                    <td>
                        <a href="${pageContext.request.contextPath}/students?action=edit&id=${student.studentId}">
                            Sửa
                        </a>

                        <form action="${pageContext.request.contextPath}/students"
                              method="post"
                              style="display:inline;">

                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="studentId"
                                   value="${student.studentId}">

                            <button type="submit"
                                    onclick="return confirm('Bạn có chắc chắn muốn xóa sinh viên này?');">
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
<%@ include file="/WEB-INF/views/layout/footer.jsp" %>
