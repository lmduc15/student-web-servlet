<%@ page pageEncoding="UTF-8" %>
<%-- Layout: phần mở đầu chung của mọi trang (DOCTYPE, <head>, mở <body>).

     Cách dùng trong một trang:
         <c:set var="pageTitle" value="Danh sách lớp học"/>
         <%@ include file="/WEB-INF/views/layout/header.jsp" %>

     <%@ include %> là STATIC include: lúc biên dịch, nội dung file này được chép thẳng vào trang
     gọi nó, giống như copy-paste. Vì vậy ${pageTitle} do trang gọi c:set ở trên đọc được ở đây.

     File này chỉ khai báo pageEncoding (để Tomcat đọc đúng tiếng Việt trong chính file này).
     contentType đã được khai báo ở trang gọi; khai báo lại sẽ bị trùng. --%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>${pageTitle}</title>
</head>
<body>
