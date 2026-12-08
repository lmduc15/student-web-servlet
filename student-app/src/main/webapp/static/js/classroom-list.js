/*
 * Trang danh sách lớp (/classrooms): xoá lớp bằng Fetch, không tải lại trang.
 *
 * Luồng:
 *   bấm Xóa -> confirm (onclick có sẵn trong JSP) -> sự kiện submit của form
 *     -> chặn submit mặc định (preventDefault) -> DELETE /api/classrooms/{id}
 *        204       -> xoá dòng <tr> khỏi bảng, hiện thông báo xanh
 *        404 / 409 -> hiện message lỗi đỏ, giữ nguyên bảng
 *
 * "Progressive enhancement": form POST cũ vẫn còn trong HTML. Nếu file JS này không tải được,
 * nút Xóa vẫn chạy theo cách cũ (POST /classrooms -> ClassroomViewController -> redirect).
 */
document.addEventListener('DOMContentLoaded', function () {
    const table = document.getElementById('classroom-table');
    const messageBox = document.getElementById('js-message');
    if (!table) {
        return; // danh sách rỗng -> JSP không render bảng, không có gì để xử lý
    }

    // URL API do JSP truyền sang (đã có contextPath). File .js không chạy được EL ${...} nên phải lấy như vậy.
    const apiUrl = table.dataset.apiUrl;

    // Một listener trên cả bảng thay vì gắn vào từng form ("event delegation"):
    // sự kiện submit của form con "nổi bọt" (bubble) lên tới table.
    table.addEventListener('submit', async function (event) {
        const form = event.target;
        if (!form.classList.contains('js-delete-form')) {
            return;
        }
        event.preventDefault(); // không gửi form POST theo cách cũ nữa

        const id = form.dataset.id;
        const button = form.querySelector('button');
        button.disabled = true; // tránh bấm nhiều lần trong lúc chờ server

        try {
            await apiRequest('DELETE', apiUrl + '/' + id);
            form.closest('tr').remove();
            showMessage('Xoá lớp học thành công!', 'green');
            showEmptyStateIfNeeded();
        } catch (error) {
            // error là ApiError (xem api.js): error.status = 404, 409, 0 (mất kết nối)...
            showMessage(error.message, 'red');
            button.disabled = false;
        }
    });

    function showMessage(text, color) {
        // textContent (không dùng innerHTML): text được hiển thị nguyên văn, không bị hiểu là HTML
        // -> chặn chèn <script> (XSS). Đây là bản JS của <c:out> trong JSP.
        messageBox.textContent = text;
        messageBox.style.color = color;
        messageBox.hidden = false;
    }

    function showEmptyStateIfNeeded() {
        if (table.tBodies[0].rows.length === 0) {
            const empty = document.createElement('p');
            empty.textContent = 'Chưa có lớp học nào.';
            table.replaceWith(empty);
        }
    }
});
