/*
 * Hàm dùng chung để gọi REST API bằng Fetch. Các trang JSP nhúng file này trước file JS riêng của trang.
 *
 * Quy ước với REST Controller (xem ClassroomRestController, JsonResponses):
 *   - Thành công: 200/201 kèm JSON, hoặc 204 không có body.
 *   - Lỗi: status 4xx/5xx kèm JSON { "message": "..." }.
 *
 * Lưu ý quan trọng về fetch(): fetch CHỈ báo lỗi (reject) khi không kết nối được (mất mạng, server tắt).
 * Server trả 404/409/500 thì fetch vẫn "thành công" — phải tự kiểm tra response.ok (true khi status 200–299).
 */

/** Lỗi khi gọi API, mang theo HTTP status để trang tự quyết hiển thị gì (status 0 = không kết nối được). */
class ApiError extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}

/**
 * Gửi request tới API.
 * @param {string} method  'GET' | 'POST' | 'PUT' | 'DELETE'
 * @param {string} url     URL đầy đủ, đã có contextPath (JSP truyền sang qua data-* attribute)
 * @param {object} [body]  object JS sẽ được gửi dạng JSON (dùng cho POST/PUT ở bước ②)
 * @returns {Promise<any>} dữ liệu JSON đã parse, hoặc null nếu 204
 * @throws {ApiError}
 */
async function apiRequest(method, url, body) {
    const options = {
        method: method,
        headers: { 'Accept': 'application/json' }
    };
    if (body !== undefined) {
        // Gửi JSON: phải khai báo Content-Type để server biết cách đọc body.
        options.headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(body);
    }

    let response;
    try {
        response = await fetch(url, options);
    } catch (networkError) {
        throw new ApiError(0, 'Không kết nối được tới server. Vui lòng thử lại.');
    }

    if (response.status === 204) {
        return null;
    }

    // Body có thể không phải JSON (ví dụ trang lỗi HTML của Tomcat) -> null thay vì văng lỗi parse.
    const data = await response.json().catch(() => null);

    if (!response.ok) {
        const message = data && data.message
            ? data.message
            : 'Có lỗi xảy ra (HTTP ' + response.status + ').';
        throw new ApiError(response.status, message);
    }
    return data;
}
