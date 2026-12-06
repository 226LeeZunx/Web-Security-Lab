<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Level ${level.number} - <c:out value="${level.title}"/></title>
  <link rel="stylesheet" href="${ctx}/assets/lab.css">
</head>
<body>
<%@ include file="header.jspf" %>

<main>
  <p class="crumb"><span class="pill ${level.secure ? 'ok' : 'bad'}">Level ${level.number}</span>
    <code><c:out value="${level.servletName}"/></code></p>
  <h1><c:out value="${level.title}"/></h1>
  <p class="lead"><c:out value="${level.tagline}"/></p>

  <c:if test="${not empty flash}">
    <div class="flash ${flash.type}"><c:out value="${flash.message}"/></div>
  </c:if>

  <section class="grid2">
    <div class="panel">
      <h2>Upload</h2>
      <form action="${ctx}${level.uploadPath}" method="post" enctype="multipart/form-data">
        <input type="file" name="file" required>
        <button type="submit">Upload</button>
      </form>

      <h2>Danh sách file (đọc file)</h2>
      <c:choose>
        <c:when test="${empty files}">
          <p class="muted">Chưa có file nào.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table>
              <thead>
                <tr><th>Tên</th><th>Dung lượng</th><c:if test="${level.secure}"><th>Lưu trên đĩa</th></c:if><th></th></tr>
              </thead>
              <tbody>
                <c:forEach var="f" items="${files}">
                  <tr>
                    <td><c:out value="${f.name}"/></td>
                    <td>${f.size}</td>
                    <c:if test="${level.secure}"><td><code><c:out value="${f.storedAs}"/></code></td></c:if>
                    <td>
                      <c:choose>
                        <c:when test="${level.secure}">
                          <a href="${f.url}">Tải về</a>
                        </c:when>
                        <c:otherwise>
                          <a href="${f.url}" target="_blank" rel="noopener">Mở file</a>
                        </c:otherwise>
                      </c:choose>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>

      <form action="${ctx}/reset?n=${level.number}" method="post" class="inline">
        <button type="submit" class="ghost">Xoá hết file của level này</button>
      </form>
    </div>

    <div class="panel">
      <h2>Phòng thủ ở level này</h2>
      <ul class="list ok">
        <c:forEach var="d" items="${level.defenses}"><li><c:out value="${d}"/></li></c:forEach>
      </ul>
      <h2>${level.secure ? 'Còn lại' : 'Lỗi còn lại'}</h2>
      <ul class="list ${level.secure ? 'ok' : 'bad'}">
        <c:forEach var="w" items="${level.weaknesses}"><li><c:out value="${w}"/></li></c:forEach>
      </ul>
      <h2>Code chính</h2>
      <pre class="code"><c:out value="${level.code}"/></pre>
    </div>
  </section>

  <h2>Kịch bản demo</h2>
  <c:forEach var="a" items="${level.attacks}">
    <div class="attack">
      <h3><c:out value="${a.title}"/></h3>
      <p><c:out value="${a.steps}"/></p>
      <c:if test="${not empty a.sample}">
        <p><a class="btn" href="${ctx}/sample?f=${a.sample}">Tải file mẫu ${a.sample}</a></p>
      </c:if>
      <c:if test="${not empty a.command}">
        <pre class="code"><c:out value="${a.command}"/></pre>
      </c:if>
      <p class="expect"><strong>Kết quả:</strong> <c:out value="${a.expected}"/></p>
    </div>
  </c:forEach>

  <div class="pager">
    <c:if test="${level.number > 1}"><a href="${ctx}/level?n=${level.number - 1}">← Level ${level.number - 1}</a></c:if>
    <c:if test="${level.number < 5}"><a href="${ctx}/level?n=${level.number + 1}">Level ${level.number + 1} →</a></c:if>
  </div>
</main>
</body>
</html>
