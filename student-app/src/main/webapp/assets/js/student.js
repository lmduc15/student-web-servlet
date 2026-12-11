// File .js là file tĩnh, Tomcat không xử lý EL ${...} trong đây,
// nên URL API được JSP truyền sang qua thuộc tính data-api-url của <tbody>.

const studentList = document.getElementById("student-list");
const apiUrl = studentList.dataset.apiUrl;

// Tải danh sách sinh viên từ API rồi vẽ ra bảng
function loadStudents() {
    fetch(apiUrl)
        .then(response => {
            if (!response.ok) {
                throw new Error("Không thể tải danh sách sinh viên");
            }
            return response.json();
        })
        .then(students => {
            if (students.length === 0) {
                showMessage("Chưa có sinh viên nào.");
                return;
            }
            students.forEach(student => studentList.appendChild(renderRow(student)));
        })
        .catch(error => {
            console.error("Lỗi:", error);
            showMessage("Không thể tải danh sách sinh viên.");
        });
}

// Tạo một hàng <tr> cho một sinh viên.
// Dùng textContent thay vì innerHTML: dữ liệu do người dùng nhập (ví dụ tên)
// được hiển thị như chữ thường, không bị trình duyệt chạy như HTML/JS (chống XSS).
function renderRow(student) {
    const row = document.createElement("tr");
    row.dataset.studentId = student.studentId;

    row.appendChild(createCell(student.studentId));
    row.appendChild(createCell(student.name));
    row.appendChild(createCell(student.age));
    row.appendChild(createCell(student.classroom?.className ?? "Chưa có lớp"));

    const actionCell = document.createElement("td");
    actionCell.appendChild(createButton("edit", "Sửa"));
    actionCell.append(" ");
    actionCell.appendChild(createButton("delete", "Xoá"));
    row.appendChild(actionCell);

    return row;
}

function createCell(text) {
    const cell = document.createElement("td");
    cell.textContent = text;
    return cell;
}

// data-action cho biết nút này làm gì, để listener chung trên <tbody> phân biệt
function createButton(action, label) {
    const button = document.createElement("button");
    button.type = "button";
    button.dataset.action = action;
    button.textContent = label;
    return button;
}

// Thay toàn bộ nội dung bảng bằng một dòng thông báo
function showMessage(text) {
    const row = document.createElement("tr");
    const cell = createCell(text);
    cell.colSpan = 5;
    row.appendChild(cell);
    studentList.replaceChildren(row);
}

function editStudent(studentId) {
    console.log("Edit student ID:", studentId);
    alert("Chức năng sửa sinh viên ID: " + studentId + " chưa được triển khai.");
}

function deleteStudent(studentId, row) {
    const confirmed = confirm("Bạn có chắc chắn muốn xoá sinh viên ID: " + studentId + "?");
    if (!confirmed) {
        return;
    }

    fetch(apiUrl + "/" + studentId, { method: "DELETE" })
        .then(response => {
            if (!response.ok) {
                throw new Error("Không thể xoá sinh viên " + studentId);
            }
            row.remove();

            // Xoá hết hàng thì hiện lại thông báo thay vì để bảng trống
            if (studentList.children.length === 0) {
                showMessage("Chưa có sinh viên nào.");
            }
        })
        .catch(error => {
            console.error(error);
            alert(error.message);
        });
}

// Event delegation
studentList.addEventListener("click", event => {
    const button = event.target.closest("button[data-action]");
    if (!button) {
        return; // bấm vào chỗ khác trong bảng, không phải nút
    }

    const row = button.closest("tr");
    const studentId = row.dataset.studentId;

    if (button.dataset.action === "edit") {
        editStudent(studentId);
    } else if (button.dataset.action === "delete") {
        deleteStudent(studentId, row);
    }
});

loadStudents();
