package com.student.controller.rest;

import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;

/**
 * Hàm dùng chung để REST Controller ghi response JSON. Chỉ là vài method static, không phải design pattern:
 * mục đích là để các REST Controller không lặp lại cùng một đoạn code.
 *
 * Ghi JSON bằng Jackson so với tự ghép chuỗi:
 *   - Tự ghép:  "{\"classroomName\":\"" + name + "\"}"  -> nếu name chứa dấu " hoặc \ hoặc xuống dòng
 *               thì JSON hỏng; phải tự escape từng ký tự, tự xử lý null, số, mảng lồng nhau...
 *   - Jackson:  MAPPER.writeValue(writer, object) -> tự đọc các field của object/record, tự escape.
 */
public final class JsonResponses {

    // JsonMapper (Jackson 3) không thay đổi sau khi build và an toàn khi nhiều request dùng cùng lúc
    // -> tạo MỘT lần, dùng chung cho cả ứng dụng (tạo mới mỗi request thì tốn tài nguyên).
    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private JsonResponses() {
    }

    /** Ghi object thành JSON với status cho trước (200, 201...). */
    public static void writeJson(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        // Phải đặt Content-Type + charset TRƯỚC khi gọi getWriter(), nếu không tiếng Việt bị lỗi font.
        resp.setContentType("application/json;charset=UTF-8");
        MAPPER.writeValue(resp.getWriter(), body);
    }

    /** Ghi lỗi theo một dạng thống nhất: { "message": "..." }. JS luôn đọc được data.message. */
    public static void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        writeJson(resp, status, Map.of("message", message));
    }

    /** 204 No Content: thành công nhưng không có body (dùng cho DELETE). */
    public static void writeNoContent(HttpServletResponse resp) {
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
