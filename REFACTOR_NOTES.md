# Ghi chú refactor — Student Management Web

> File cá nhân để tự xem lại, **không commit** (đã có trong `.gitignore`).
> Viết dần theo từng phase; hết Phase 4 sẽ rà lại toàn bộ.
> Commit gốc trước khi refactor: `50b3904` — *refactor: validate input in services and load classroom via JOIN in StudentDAO*.

## Mục lục

1. [Tổng quan và tiến độ](#1-tổng-quan-và-tiến-độ)
2. [Phase 0 — Audit](#2-phase-0--audit)
3. [Phase 1 — Tách Student View Controller](#3-phase-1--tách-student-view-controller)
4. [Phase 2 — Classroom View Controller](#4-phase-2--classroom-view-controller)
5. [Phase 3 — JSP Layout](#5-phase-3--jsp-layout)
6. [Phase 4 — REST API](#6-phase-4--rest-api) *(chưa làm)*
7. [Kiến thức đáng nhớ](#7-kiến-thức-đáng-nhớ)
8. [Vấn đề còn tồn tại](#8-vấn-đề-còn-tồn-tại)
9. [Cách chạy và test lại](#9-cách-chạy-và-test-lại)
10. [Câu hỏi tự kiểm tra](#10-câu-hỏi-tự-kiểm-tra)

---

## 1. Tổng quan và tiến độ

**Mục tiêu chung:** tách Controller thành hai nhóm **cùng tồn tại, độc lập, dùng chung Service**.

- `controller.view`: trả **HTML** (forward JSP / redirect), phục vụ trình duyệt truy cập trang.
- `controller.rest`: trả **JSON**, phục vụ **JavaScript Fetch API ngay trong các trang JSP hiện tại**.

> Định hướng (chốt 2026-12-08): **JSP vẫn là frontend**, không chuyển sang React. REST API không phải
> "để dành cho React sau này" mà được JSP dùng ngay. Hai Controller không gọi lẫn nhau; không Controller
> nào gọi DAO trực tiếp. (Bản ghi chú trước ngày này từng ghi mục tiêu là React CSR — đã sai, đã sửa.)

```
                 Browser
          ┌─────────┴─────────┐
   View Controller     JavaScript Fetch (trong JSP)
          │                   │
          │            REST Controller → JSON
          └─────────┬─────────┘
                 Service → DAO → MySQL
```

Các tầng Service, DAO, Model, Config giữ nguyên kiến trúc:

```
Browser → web.xml → Controller → Service → DAO → MySQL
                        │
                        └→ forward JSP (view) hoặc JSON (rest)
```

| Phase | Nội dung | Trạng thái | Commit |
|---|---|---|---|
| 0 | Audit repo, lập kế hoạch | Xong | — |
| 1 | `StudentServlet` → `controller.view.StudentViewController` + sửa lỗi listener | Xong, đã test | `8881aad` (gộp với Phase 2) |
| 2 | `ClassroomRestController` + JSP Classroom | Xong, đã test | `8881aad` (gộp với Phase 1) |
| 3 | Layout JSP dùng chung (`header`, `navbar`, `footer`) | Xong, đã test | `2656f83` |
| — | Đổi tên `getClassName`/`setClassName` → `getClassroomName`/`setClassroomName` (ngoài kế hoạch, chuẩn bị cho JSON) | Xong, đã review + test | `17650b8` |
| — | Xoá field `students` thừa khỏi `ClassroomDTO` (ngoài kế hoạch) | Xong, đã test | `f8c9de8` |
| 4 | Thiết kế REST API (cho Fetch API trong JSP) | Thiết kế đã duyệt (6 quyết định) | — |
| 4① | Classroom: GET + DELETE API + Fetch nút Xóa | Xong, đã test (curl + Chrome headless) | chưa commit |
| 4② | Classroom: POST/PUT API + Fetch form Thêm/Sửa | Chưa làm | |
| 4③④ | Student: lặp lại ①② — **người dùng tự viết**, Claude review | Chưa làm | |

Cấu trúc controller sau Phase 2:

```
controller/
└── view/
    ├── StudentViewController.java     (trước: controller/StudentServlet.java)
    └── ClassroomViewController.java   (trước: controller/ClassroomServlet.java — chỉ có TODO)
```

---

## 2. Phase 0 — Audit

Đọc toàn bộ repo trước khi sửa, đối chiếu với kiến trúc mục tiêu. Phát hiện chính:

- Phân tầng Controller → Service → DAO đã đúng; Servlet không có SQL.
- Servlet tự `new` DAO/Service ở dạng field — chấp nhận được vì chưa có DI framework.
- `ClassroomServlet` chỉ có TODO; JSP Classroom chỉ có TODO.
- Repo có thêm `classroom/detail.jsp` và `DBTest.java` (nằm trong `src/main`).
- Không có script SQL tạo bảng trong repo.
- `CLAUDE.md` đã cũ (cấm HikariCP, ghi service còn dùng in-memory) và bị gitignore.

---

## 3. Phase 1 — Tách Student View Controller

### Mục tiêu
Đổi `StudentServlet` thành `StudentRestController` trong package `controller.view`. **Không đổi logic, URL, attribute, đường dẫn JSP.**

### Thay đổi

| File | Thay đổi |
|---|---|
| `controller/StudentServlet.java` → `controller/view/StudentViewController.java` | `git mv`, sửa dòng `package` và tên class, thêm comment đầu class |
| `WEB-INF/web.xml` | `servlet-name` và `servlet-class` trỏ sang class mới; `url-pattern` vẫn `/students` |
| `WEB-INF/web.xml` | Thêm `<listener>` cho `DatabaseContextListener` (xem bên dưới) |

### Lỗi phát hiện khi chạy thử: `Chua khoi tao pool !`

- `/students` trả 500. **Lỗi có sẵn từ commit gốc**, không do refactor (đã chạy lại commit gốc để so sánh: lỗi y hệt).
- **Nguyên nhân:** `Main` gọi `tomcat.addWebapp(...)` trỏ vào `src/main/webapp`. Class nằm ở
  `target/classes`, **không** ở `WEB-INF/classes`. Tomcat chỉ quét annotation trong
  `WEB-INF/classes` và `WEB-INF/lib`, nên `@WebListener` không được đọc → pool không được tạo →
  Servlet gọi `DatabaseConnection.getDataSource()` thì ném exception.
- Đã kiểm chứng: gắn `target/classes` vào `/WEB-INF/classes` (bản sao tạm) thì `@WebListener` chạy.
- **Cách sửa đã chọn (A):** khai báo listener trong `web.xml` — tường minh, khớp với cách đăng ký Servlet.
  Cách B (sửa `Main` để Tomcat quét `target/classes`) không chọn.
- `@WebListener` vẫn còn trong code nhưng **không có tác dụng**. Nếu sau này chuyển sang cách B thì
  phải xoá một trong hai nơi khai báo, nếu không listener bị đăng ký hai lần.

### Test
GET list/add/edit, POST add/edit/delete, F5 sau khi thêm (PRG) — hành vi giống hệt trước refactor.
Phát hiện thêm: ô "Mã sinh viên" khi thêm bị bỏ qua (gửi 999, DB tự gán id khác).

---

## 4. Phase 2 — Classroom View Controller

### Mục tiêu
Hoàn thiện CRUD + trang chi tiết cho lớp học tại `/classrooms`, dùng `ClassroomService`, không gọi DAO trực tiếp.

### Thay đổi

| File | Thay đổi |
|---|---|
| `controller/ClassroomServlet.java` → `controller/view/ClassroomViewController.java` | `git mv` rồi viết toàn bộ xử lý GET/POST, có comment |
| `WEB-INF/web.xml` | Trỏ `/classrooms` sang `ClassroomRestController` |
| `dao/StudentDAO.java`, `dao/impl/StudentDAOImpl.java` | Thêm `findByClassroomId(Integer)` (JOIN giống `findAll()` + `WHERE s.classroom_id = ?`) |
| `service/ClassroomService.java`, `service/impl/ClassroomServiceImpl.java` | Thêm `getStudentsInClassroom(Integer)` |
| `views/classroom/list.jsp` | Bảng lớp, flash message, nút Xoá dạng form POST |
| `views/classroom/form.jsp` | Form dùng chung Thêm/Sửa, hiển thị lỗi, giữ dữ liệu đã nhập |
| `views/classroom/detail.jsp` | "Sĩ số: 4/30 sinh viên" + bảng sinh viên của lớp |

Không sửa method nào có sẵn trong Service/DAO.

### Các URL

| Request | Method trong Controller | Kết quả |
|---|---|---|
| `GET /classrooms` | `showList` | forward `list.jsp` |
| `GET ?action=add` | trong `doGet` | forward `form.jsp` (trống) |
| `GET ?action=edit&id=1` | `showEditForm` | forward `form.jsp` (điền sẵn) |
| `GET ?action=detail&id=1` | `showDetail` | forward `detail.jsp` |
| `POST action=add` | `addClassroom` | redirect, hoặc forward lại form nếu lỗi |
| `POST action=edit` | `updateClassroom` | redirect, hoặc forward lại form nếu lỗi |
| `POST action=delete` | `deleteClassroom` | redirect kèm thông báo |
| action lạ / id sai | — | redirect về danh sách kèm lỗi |

### Luồng trang chi tiết (đi qua cả 4 tầng)

```
GET /classrooms?action=detail&id=1
  → ClassroomViewController.showDetail()
      ├─ classroomService.findById(1)                 → thông tin lớp (bảng classrooms)
      └─ classroomService.getStudentsInClassroom(1)    [mới]
            └─ studentDAO.findByClassroomId(1)          [mới] → bảng students
  → setAttribute("classroom"), setAttribute("students") → forward detail.jsp
```

**Vì sao cần method mới?** `ClassroomDAO` chỉ đọc bảng `classrooms`, nên `ClassroomDTO.getStudents()`
luôn rỗng khi lấy từ DB (bản in-memory cũ thì có). Không sửa `findById` cho nạp luôn sinh viên vì
`StudentServiceImpl` cũng gọi `findById` → mỗi lần gọi sẽ tốn thêm một truy vấn không cần thiết.

### Cách báo kết quả cho người dùng

| Tình huống | Cách làm | Vì sao |
|---|---|---|
| Thành công | `message` vào **session** → **redirect** | PRG: F5 không gửi lại form. Request attribute mất sau redirect, session còn. |
| Xoá lỗi / id không tồn tại | `error` vào **session** → **redirect** | Không có form để quay lại → báo ở danh sách |
| Thêm/sửa lỗi | `error` + dữ liệu đã nhập vào **request** → **forward** form | Cùng request → giữ được dữ liệu vừa gõ |

`list.jsp` hiển thị xong thì `<c:remove scope="session">` → thông báo chỉ hiện một lần (**flash message**).

### Phân chia kiểm tra dữ liệu

- **Controller:** lỗi thuộc HTTP — parameter luôn là String, `"abc"` không phải số
  (`parseInteger` trả `null` thay vì để `NumberFormatException` gây trang 500).
- **Service:** lỗi nghiệp vụ — tên lớp trống, lớp không tồn tại, **không xoá lớp còn sinh viên**.
  Service ném `IllegalArgumentException`; Controller `catch` và hiển thị `e.getMessage()`.

### Điểm đáng chú ý trong JSP

- `form.jsp` phân biệt Thêm/Sửa bằng `not empty classroom.classroomId`, **không** bằng
  `classroom != null` — vì khi Thêm bị lỗi, Controller vẫn gửi `classroom` (id = null) để điền lại form.
- Form Thêm không có ô mã lớp (DB tự tăng). Form Sửa gửi mã lớp bằng `<input type="hidden">`.
- Nút Xoá dùng form POST: GET chỉ nên đọc dữ liệu; link GET có thể bị bot/trình duyệt tự truy cập.
- `<c:out>` cho chữ người dùng nhập → escape HTML, chặn chèn `<script>` (XSS).
- `${students.size()}`: EL gọi được method của object.
- `${classroom.className}` (không phải `classroomName`) vì EL tìm theo **tên getter** `getClassName()`.

### Test (server thật + MySQL)

Tất cả đạt; DB trở về nguyên trạng sau test.

- Classroom: list, form thêm, thêm (dấu tiếng Việt đúng), flash hiện 1 lần, sĩ số `abc`, tên trống,
  sửa, sửa sĩ số trống, chi tiết (4/30 và lớp rỗng), xoá lớp còn SV (bị chặn), xoá lớp trống,
  id không tồn tại / `abc` / thiếu id / action lạ (không có trang 500).
- Hồi quy Student: list, thêm, sửa, xoá; thêm SV xong trang chi tiết lớp tăng 4/30 → 5/30.

---

## 5. Phase 3 — JSP Layout

### Mục tiêu
Tách phần HTML lặp lại ở mọi trang vào `WEB-INF/views/layout/`. Không đổi dữ liệu, chức năng hay giao diện của từng trang.

### Quyết định đã duyệt
1. `index.jsp` cũng dùng layout.
2. Bỏ link "Trang chủ" riêng ở `student/list.jsp`, `classroom/list.jsp` (navbar đã có); **giữ** "Quay lại danh sách".
3. Footer chỉ đóng thẻ, không thêm chữ.

### Thay đổi

| File | Thay đổi |
|---|---|
| `layout/header.jsp` (mới) | `<!DOCTYPE>`, `<head>` với `<title>${pageTitle}</title>`, mở `<body>` |
| `layout/navbar.jsp` (mới) | `<nav>`: Trang chủ \| Sinh viên \| Lớp học (đường dẫn có `contextPath`) |
| `layout/footer.jsp` (mới) | `</body></html>` |
| `index.jsp`, `student/list.jsp`, `student/form.jsp`, `classroom/list.jsp`, `classroom/form.jsp`, `classroom/detail.jsp` | Thay khối đầu trang bằng `c:set pageTitle` + include header/navbar; thay `</body></html>` bằng include footer. `index.jsp` thêm dòng `taglib` (để dùng `c:set`). |

Không đổi: Controller, Service, DAO, `web.xml`, URL, tên attribute, nội dung bảng/form.

Mẫu đầu và cuối mỗi trang:

```jsp
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Danh sách lớp học"/>
<%@ include file="/WEB-INF/views/layout/header.jsp" %>
<%@ include file="/WEB-INF/views/layout/navbar.jsp" %>
   ... nội dung riêng ...
<%@ include file="/WEB-INF/views/layout/footer.jsp" %>
```

### Vì sao dùng `<%@ include %>` (static) thay vì `<jsp:include>` (dynamic)

| | `<%@ include file="..." %>` | `<jsp:include page="..."/>` |
|---|---|---|
| Khi nào gộp | Lúc **biên dịch** JSP (chép nội dung vào, như copy-paste) | Lúc **chạy**, mỗi request (gọi sang trang khác rồi ghép kết quả) |
| Biến dùng chung | Có — `${pageTitle}` set ở trang gọi đọc được trong header | Không chung page scope; phải truyền qua `<jsp:param>` |
| Rủi ro | Sửa layout: Tomcat thường tự biên dịch lại; nếu không thấy đổi thì khởi động lại | Tiếng Việt trong `<jsp:param>` dễ lỗi mã hoá ở request GET |

### Chi tiết kỹ thuật đáng nhớ

- File layout chỉ có `<%@ page pageEncoding="UTF-8" %>`, **không** khai báo lại `contentType` — trang gọi đã có; static include mà khai báo khác nhau sẽ lỗi biên dịch.
- Layout nằm trong `WEB-INF` → không truy cập trực tiếp được (đã thử: 404).
- Navbar dùng `${pageContext.request.contextPath}/...` (đường dẫn tuyệt đối) để link đúng ở mọi URL.

### Test
- Lưu HTML của 8 trang **trước** khi sửa, so với **sau** khi sửa (`diff -w`): mỗi trang chỉ thêm `<nav>`,
  2 trang danh sách bỏ link "Trang chủ" cũ, còn lại chỉ khác dòng trống. Tiêu đề tab của cả 8 trang giữ nguyên.
- Chức năng: thêm/sửa/xoá lớp và sinh viên, flash message hiện một lần, form lỗi giữ dữ liệu và vẫn có navbar,
  xoá lớp còn sinh viên bị chặn, 3 link navbar trả 200. DB trở về nguyên trạng.

## 6. Phase 4 — REST API

*(Đang thiết kế, chưa code. Ghi chi tiết sau khi người dùng duyệt.)*

Chốt từng quyết định một, theo thứ tự phụ thuộc:

| # | Quyết định | Kết quả |
|---|---|---|
| 1 | Thao tác nào trên JSP dùng Fetch | **F2**: nút Xóa + form Thêm/Sửa (chốt 2026-12-08) |
| 2 | Chia bước triển khai | **C** (chốt 2026-12-08): ① Classroom GET + DELETE + Fetch nút Xóa → ② Classroom POST/PUT + Fetch form → ③ Student như ① → ④ Student như ②. Mỗi bước test + commit riêng |
| 3 | Định dạng request body + thư viện JSON | **J1** (chốt 2026-12-08): body JSON, đọc/ghi bằng **Jackson** — người dùng đồng ý rõ ràng thêm dependency (ngoại lệ so với `CLAUDE.md`). Yêu cầu kèm: khi triển khai phải có phần **so sánh các cách gửi dữ liệu lên (JSON / form / tự viết) và cách ghi JSON trả về** |
| 4 | Cấu trúc JSON | **R1** (chốt 2026-12-08): record riêng trong `controller/rest/dto/` — `ClassroomRequest`, `ClassroomResponse`, `StudentRequest` (có `classroomId` phẳng, khớp form), `StudentResponse`, `ClassroomSummary`. Controller chuyển DTO ↔ record. Lý do: giải quyết cả chiều trả về (`"students": []`) lẫn chiều gửi lên (StudentDTO bắt JSON lồng `classroom`) |
| 5 | Báo lỗi 400/404/409 | **E2** (chốt 2026-12-08): thêm `NotFoundException`, `ConflictException` trong `com.student.exception`, **kế thừa `IllegalArgumentException`**; Service ném đúng loại. REST Controller catch riêng → 404/409, còn lại `IllegalArgumentException` → 400. View Controller không phải sửa (lớp cha bắt được lớp con) |
| 6 | Ai viết phần code nào | **W3** (chốt 2026-12-08): Classroom (bước ①②) Claude viết trọn hạ tầng + logic, comment kỹ làm **mẫu**; Student (bước ③④) người dùng tự viết theo mẫu (kể cả sửa `throw` trong `StudentServiceImpl`), Claude review |

**Để sau — F3 (chưa quyết, cần nhắc lại):** JS dựng toàn bộ bảng danh sách từ `GET /api/...`;
View Controller chỉ còn forward khung JSP theo URL (không gọi Service, không còn `doPost`).
Hoãn vì khối lượng lớn (viết lại phần JSTL bằng JS cho 5 trang) và làm JSP gần như chỉ còn HTML tĩnh.

Ý nghĩa các phương án Fetch:
- F1: chỉ nút Xóa.
- F2: Xóa + form Thêm/Sửa (lỗi nhập liệu hiện ngay trên form, không tải lại trang).
- F3: toàn bộ, kể cả bảng danh sách.

### Bước ① — Classroom: đọc + xoá (Claude viết làm mẫu)

**Endpoint**

| Request | Thành công | Lỗi |
|---|---|---|
| `GET /api/classrooms` | 200 `[{classroomId, classroomName, quantity}, ...]` | — |
| `GET /api/classrooms/{id}` | 200 `{...}` | 400 id không phải số nguyên dương, 404 |
| `GET /api/classrooms/{id}/students` | 200 `[{studentId, name, age, classroom:{classroomId, classroomName}}]` (lớp trống → `[]`) | 400, 404 |
| `DELETE /api/classrooms/{id}` | 204 (không body) | 400, 404, **409** lớp còn sinh viên |
| `DELETE /api/classrooms` | — | 405 (không cho xoá cả danh sách) |
| `POST`, `PUT` | — | 405 tạm thời (làm ở bước ②) |
| Đường dẫn lạ (`/api/classrooms/1/xyz`) | — | 404 |

Lỗi luôn là JSON `{ "message": "..." }`, không bao giờ là trang HTML lỗi của Tomcat.

**File**

| File | Vai trò |
|---|---|
| `pom.xml` gốc + `student-app/pom.xml` | Thêm `tools.jackson.core:jackson-databind` **3.3.0** (Jackson 3, package `tools.jackson.*`) |
| `exception/NotFoundException`, `exception/ConflictException` (mới) | Kế thừa `IllegalArgumentException` → View Controller không phải sửa; REST map 404/409 |
| `service/impl/ClassroomServiceImpl` | 2 chỗ "không tồn tại" → `NotFoundException`; "còn sinh viên" → `ConflictException`. Message giữ nguyên |
| `controller/rest/dto/ClassroomResponse`, `ClassroomSummary`, `StudentResponse` (mới) | `record` cho JSON, có `static from(dto)` để chuyển DTO → record |
| `controller/rest/JsonResponses` (mới) | `writeJson`, `writeError` (`{message}`), `writeNoContent` (204). Một `JsonMapper` dùng chung |
| `controller/rest/ClassroomRestController` (mới) | `doGet`, `doDelete`; `splitPath` đọc `getPathInfo()`; `parseId`; `writeServiceError` đổi exception → status |
| `WEB-INF/web.xml` | Đăng ký `/api/classrooms/*` |
| `static/js/api.js` (mới) | `apiRequest(method, url, body)` + `ApiError(status, message)` |
| `static/js/classroom-list.js` (mới) | Bắt submit form xoá → `DELETE` → xoá `<tr>` / hiện lỗi |
| `classroom/list.jsp` | `<p id="js-message">`, `data-api-url` trên bảng, `class="js-delete-form" data-id` trên form, 2 thẻ `<script>` |

**Luồng xoá trên trang**

```
bấm Xóa → confirm() (onclick có sẵn) → sự kiện submit → classroom-list.js chặn (preventDefault)
  → apiRequest('DELETE', '/api/classrooms/7')
       204 → xoá <tr>, hiện "Xoá lớp học thành công!" (xanh); hết dòng → "Chưa có lớp học nào."
       409/404/400 → hiện data.message (đỏ), giữ nguyên bảng
       mất kết nối → ApiError(status 0) → "Không kết nối được tới server..."
Không có JS → form POST /classrooms như cũ (progressive enhancement).
```

**Điểm kỹ thuật đáng nhớ**

- `url-pattern="/api/classrooms/*"` khớp cả `/api/classrooms`; `getPathInfo()`: `null` | `"/"` | `"/7"` | `"/7/students"`.
- Thứ tự `instanceof` trong `writeServiceError`: `NotFoundException`, `ConflictException` **trước** `IllegalArgumentException` (lớp con trước lớp cha).
- `JacksonException` (Jackson 3) kế thừa `RuntimeException` → nếu bắt `RuntimeException` chung thì lỗi JSON cũng rơi vào đó.
- `resp.setContentType("application/json;charset=UTF-8")` **trước** `getWriter()`, nếu không tiếng Việt lỗi.
- Lỗi 500: chi tiết ghi vào log server (`log(...)`), client chỉ nhận câu chung — không lộ stack trace/SQL.
- `fetch()` chỉ reject khi **không kết nối được**; 404/409/500 vẫn resolve → phải tự kiểm tra `response.ok`.
- File `.js` tĩnh không chạy EL `${...}` → JSP truyền URL qua `data-api-url`, JS đọc `dataset.apiUrl`.
- Event delegation: một listener `submit` trên `<table>` thay cho mỗi form một listener.
- `textContent` thay cho `innerHTML` → chặn XSS (bản JS của `<c:out>`).
- `GET /{id}/students`: kiểm tra lớp tồn tại trước → phân biệt "lớp không có" (404) với "lớp chưa có ai" (200 `[]`).

**Test**

- `curl` 15 trường hợp: 200/204/400/404/405/409, `Content-Type: application/json;charset=UTF-8`, JSON hợp lệ (`python3 -m json.tool`),
  tên lớp có dấu `"` được escape thành `\"`, xoá xong gọi lại → 404.
- **Chrome headless** (điều khiển qua DevTools Protocol): bấm Xóa lớp thử → dòng biến mất + thông báo xanh; bấm Xóa lớp 1 →
  thông báo đỏ "còn sinh viên"; cả hai **không tải lại trang**. Console chỉ có 404 `favicon.ico` (app chưa có icon) và 409 (đúng kỳ vọng).
- Hồi quy: form POST xoá cũ vẫn chạy; View Controller vẫn bắt được `NotFoundException`/`ConflictException`; 8 trang JSP trả 200.
- DB trở về nguyên trạng (2 lớp, 5 sinh viên).

### So sánh: gửi dữ liệu lên server (yêu cầu ở quyết định 3)

| | JSON (đã chọn — J1) | Dạng form (`URLSearchParams`) | JSON + tự viết bộ đọc |
|---|---|---|---|
| JS gửi | `body: JSON.stringify({classroomName, quantity})`, header `Content-Type: application/json` | `body: new URLSearchParams(new FormData(form))` | như J1 |
| Body trên đường truyền | `{"classroomName":"Java","quantity":30}` | `classroomName=Java&quantity=30` | như J1 |
| Server đọc | `MAPPER.readValue(req.getReader(), ClassroomRequest.class)` | `req.getParameter("classroomName")` | tự phân tích chuỗi: dấu ngoặc, nháy, escape, số, null... |
| Kiểu dữ liệu | Có kiểu: số là số, `null`, mảng, object lồng | Mọi thứ là **String**, tự chuyển kiểu | Tự xử lý |
| PUT | Ổn | Tomcat mặc định chỉ đọc form body cho **POST** → `getParameter` = `null` với PUT | Ổn |
| Lỗi cú pháp | Jackson ném `JacksonException` → trả 400 | Không có khái niệm "sai cú pháp" | Tự phát hiện |
| Thực tế | Chuẩn của REST API (Spring `@RequestBody` cũng dùng Jackson) | Form HTML truyền thống (View Controller đang dùng) | Chỉ để học |

### So sánh: ghi JSON trả về

| | Jackson (đã chọn) | Tự ghép chuỗi |
|---|---|---|
| Code | `MAPPER.writeValue(resp.getWriter(), ClassroomResponse.from(dto))` | `"{\"classroomName\":\"" + name + "\"}"` |
| Ký tự đặc biệt | Tự escape: tên `Lớp "A"` → `"Lớp \"A\""` | Quên escape → JSON hỏng, JS `res.json()` lỗi |
| `null`, số, mảng, object lồng | Tự xử lý | Viết tay từng trường hợp |
| Đổi cấu trúc JSON | Sửa `record` | Sửa mọi chỗ ghép chuỗi |
| Tên field | Lấy từ getter / thành phần record | Gõ tay, dễ lệch |

---

## 7. Kiến thức đáng nhớ

| Khái niệm | Tóm tắt | So với JavaScript |
|---|---|---|
| `web.xml` mapping | Tomcat tìm Servlet theo **tên class đầy đủ**. Đổi package mà quên sửa → compile được nhưng chạy lỗi `ClassNotFoundException`. | Giống khai báo route trỏ tới file component |
| Annotation | Chỉ là nhãn (metadata); phải có container **quét** thì mới có tác dụng. | Như file route Next.js đặt ngoài `pages/` — đúng cú pháp nhưng framework không tìm thấy |
| Một instance Servlet | Tomcat tạo **một** object Servlet cho mọi request → field chỉ nên chứa thứ dùng chung (service), không chứa dữ liệu của request. | |
| Forward vs Redirect | Forward: cùng request, URL không đổi, giữ attribute. Redirect: trình duyệt gửi request **mới**, attribute mất. | |
| PRG | POST xong redirect sang GET → F5 không gửi lại form. | |
| Scope | `request` sống một request; `session` sống qua nhiều request của cùng người dùng. | request ≈ props một lần render; session ≈ state ở cấp cao hơn, không mất khi chuyển trang |
| Flash message | Lưu vào session trước redirect, hiển thị xong thì xoá. | |
| `git mv` | Git ghi nhận **đổi tên**, giữ lịch sử file. | |
| Regression test | Sửa A thì test lại B nếu chúng dùng chung code (DAO, `web.xml`). | |
| Static include `<%@ include %>` | Gộp file lúc biên dịch, dùng chung biến với trang gọi. | Gần giống `import` một partial template; khác React component vì không có props, chỉ chép nội dung |
| Snapshot test (so HTML trước/sau) | Refactor giao diện: lưu output trước khi sửa, so với sau để thấy chính xác cái gì đổi. | Giống snapshot test của Jest |

---

## 8. Vấn đề còn tồn tại

Phát hiện trong quá trình làm, **chưa sửa** vì ngoài phạm vi các phase:

| # | Vấn đề | Ở đâu |
|---|---|---|
| 1 | Form thêm sinh viên bắt nhập mã nhưng DB tự tăng → mã nhập bị bỏ qua | `student/form.jsp`, `StudentRestController` |
| 2 | `/students` văng trang 500 khi nhập sai (chữ vào ô số, id không tồn tại khi sửa/xoá) | `StudentRestController` |
| 3 | Thêm/sửa sinh viên với lớp không tồn tại → redirect im lặng, không báo lỗi | `StudentRestController` |
| 4 | Lỗi DB (`RuntimeException` bọc `SQLException`) → trang 500 ở cả hai controller | Controller |
| 5 | Thông báo lỗi từ Service không dấu (`"Lop hoc khong ton tai!"`) | `*ServiceImpl` |
| 6 | Service không kiểm tra sĩ số âm/0 (form có `min="1"` nhưng gửi request trực tiếp vẫn lọt) | `ClassroomServiceImpl` |
| 7 | Chưa kiểm tra sĩ số tối đa khi thêm sinh viên vào lớp | `StudentServiceImpl` |
| 8 | ~~`ClassroomDTO`: field `classroomName` nhưng getter `getClassName()`~~ — **đã sửa** ở commit `17650b8` (người dùng tự làm: đổi getter + setter, sửa 12 chỗ gọi Java/JSP, xoá TODO cũ). Field `students` (+ `addStudent`/`removeStudent`/`getStudents`) cũng đã xoá theo yêu cầu người dùng — Claude làm, commit `f8c9de8` | `ClassroomDTO` |
| 9 | JSP student chưa dùng `<c:out>` | `student/*.jsp` |
| 10 | `CLAUDE.md` đã cũ; lệnh chạy đúng phải thêm `-pl student-app` | `CLAUDE.md` |
| 11 | Không có script SQL tạo bảng trong repo | — |
| 12 | `@WebListener` còn trong code nhưng không có tác dụng | `DatabaseContextListener` |

---

## 9. Cách chạy và test lại

```bash
docker compose up -d                      # MySQL
set -a; source .env; set +a               # nạp MYSQL_PASSWORD
mvn -pl student-app compile exec:exec     # chạy từ thư mục gốc (Ctrl + C để dừng)
```

Xem DB đúng dấu tiếng Việt:

```bash
docker exec -it student-management-mysql mysql --default-character-set=utf8mb4 -u student_app -p student_management
```

Checklist test tay:

- [ ] Mọi trang có navbar "Trang chủ | Sinh viên | Lớp học", tiêu đề tab đúng từng trang

- [ ] `/classrooms`: thêm lớp → thấy thông báo xanh; F5 → thông báo mất, không thêm trùng
- [ ] Thêm lớp với sĩ số để trống/chữ → lỗi đỏ, tên đã nhập vẫn còn
- [ ] Sửa lớp → form điền sẵn, cập nhật được
- [ ] Xem sinh viên của lớp → "x/y sinh viên"; lớp trống → "Lớp chưa có sinh viên nào."
- [ ] Xoá lớp còn sinh viên → bị chặn; xoá lớp trống → thành công
- [ ] `/classrooms?action=edit&id=999999` → về danh sách, báo "Lớp học không tồn tại!"
- [ ] `/students`: thêm, sửa, xoá vẫn chạy; F5 sau khi thêm không bị thêm trùng

Xem lại thay đổi trong Git:

```bash
git log --oneline
git show --stat -M 8881aad                                              # Phase 1 + 2: danh sách file
git show -M 8881aad -- student-app/src/main/webapp/WEB-INF/web.xml      # chỉ xem web.xml
git show 8881aad:student-app/src/main/java/com/student/controller/view/ClassroomViewController.java   # nội dung file tại commit đó
```

---

## 10. Câu hỏi tự kiểm tra

1. Nếu xoá khối `<listener>` trong `web.xml`, trang nào lỗi và vì sao?
2. Vì sao thêm thành công thì **redirect**, còn thêm lỗi thì **forward**?
3. Vì sao thông báo thành công lưu vào **session** chứ không phải **request**?
4. Trong `form.jsp`, đổi điều kiện thành `${classroom != null}` thì khi nhập sĩ số `abc` lúc Thêm, chuyện gì xảy ra?
5. Quy tắc "không xoá lớp còn sinh viên" nằm ở tầng nào? Vì sao không đặt ở Controller?
6. Vì sao không sửa `ClassroomService.findById()` để nạp luôn danh sách sinh viên?
7. Vì sao `header.jsp` đọc được `${pageTitle}` do trang gọi `c:set`? Nếu đổi sang `<jsp:include>` thì còn đọc được không?
8. Nếu thêm `contentType="text/html;charset=ISO-8859-1"` vào `header.jsp` thì chuyện gì xảy ra?
