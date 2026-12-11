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

    <tbody id="student-list">
    </tbody>
</table>

<script>
    fetch("${pageContext.request.contextPath}/api/students")
        .then(response => {
            if (!response.ok) {
                throw new Error("Không thể tải danh sách sinh viên");
            }
            return response.json();
        })
        .then(data => {
            const studentList = document.getElementById("student-list");

            if (data.length === 0) {
                studentList.innerHTML =
                    '<tr><td colspan="5">Chưa có sinh viên nào.</td></tr>';
                return;
            }

            data.forEach(student => {
                const row = document.createElement("tr");

                row.dataset.studentId = student.studentId;
                row.innerHTML = `
                    <td>\${student.studentId}</td>
                    <td>\${student.name}</td>
                    <td>\${student.age}</td>
                    <td>\${student.classroom?.className ?? "Chưa có lớp"}</td>
                    <td>
                        <button type="button"
                                onclick="editStudent(\${student.studentId})">
                            Sửa
                        </button>

                        <button type="button"
                                onclick="deleteStudent(\${student.studentId})">
                            Xóa
                        </button>
                    </td>
                `;

                studentList.appendChild(row);
            });
        })
        .catch(error => {
            console.error("Lỗi:", error);
            document.getElementById("student-list").innerHTML =
                '<tr><td colspan="5">Không thể tải danh sách sinh viên.</td></tr>';
        });

    function editStudent(studentId) {
        console.log("Edit student ID:", studentId);
        alert("Chức năng sửa sinh viên ID: " + studentId + " chưa được triển khai.");
    }

    function deleteStudent(studentId) {

        const confirmed = confirm(
            "Bạn có chắc chắn muốn xóa sinh viên ID: " + studentId + "?"
        );

        if (!confirmed) {
            return
        }
        fetch(
            "${pageContext.request.contextPath}/api/students/" + studentId,
            {
                method: "DELETE"
            }
        )
            .then(response => {
                if (!response.ok) {
                    throw new Error("Không thể xoá sinh viên" + studentId);
                }
                const row = document.querySelector('tr[data-student-id="' + studentId + '"]');
                if (row) {
                    row.remove();
                }
            })
            .catch(error => {
                console.error(error);
                alert(error.message)
            })
    }
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
