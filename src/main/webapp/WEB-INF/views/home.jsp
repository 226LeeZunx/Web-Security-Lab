<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Lab 06 - Unrestricted File Upload</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/lab.css">
</head>
<body>
<%@ include file="header.jspf" %>

<main>
  <h1>Unrestricted File Upload</h1>
  <p class="lead">
    Cùng một chức năng upload và đọc file, được vá dần qua 5 level. Mỗi level dùng một servlet riêng,
    mỗi level fix thêm một lớp lỗi cho đến khi không còn lỗi nào.
  </p>

  <div class="cards">
    <c:forEach var="l" items="${levels}">
      <a class="card ${l.secure ? 'secure' : ''}" href="${pageContext.request.contextPath}/level?n=${l.number}">
        <span class="num">Level ${l.number}</span>
        <strong><c:out value="${l.title}"/></strong>
        <span class="muted"><c:out value="${l.tagline}"/></span>
        <code><c:out value="${l.servletName}"/></code>
      </a>
    </c:forEach>
  </div>

  <h2>Ma trận lỗ hổng</h2>
  <div class="table-wrap">
    <table class="matrix">
      <thead>
        <tr>
          <th>Lỗ hổng</th>
          <th>L1</th><th>L2</th><th>L3</th><th>L4</th><th>L5</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="v" items="${vulns}">
          <tr>
            <td><c:out value="${v.name}"/></td>
            <c:forEach var="s" items="${v.states}">
              <td class="st ${s}">
                <c:choose>
                  <c:when test="${s == 'ok'}">Đã fix</c:when>
                  <c:when test="${s == 'part'}">Một phần</c:when>
                  <c:otherwise>Còn lỗi</c:otherwise>
                </c:choose>
              </td>
            </c:forEach>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </div>

  <h2>Cấu trúc project</h2>
  <pre class="code">lab.servlet.Level1UploadServlet ... Level5UploadServlet   mỗi level một servlet upload
lab.servlet.Level5DownloadServlet                        đọc file an toàn (Level 5)
lab.servlet.LevelPageServlet / HomeServlet               hiển thị trang (MVC)
lab.servlet.SampleServlet / ResetServlet                 tải file mẫu / xoá dữ liệu demo
lab.util.FileRules / UploadStore                         logic kiểm tra và nơi lưu file
WEB-INF/views/*.jsp                                      giao diện</pre>
</main>
</body>
</html>
