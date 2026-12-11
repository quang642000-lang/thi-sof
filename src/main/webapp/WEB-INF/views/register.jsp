<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8"/>
    <title>Đăng ký — Library Mini</title>
    <style>
        body { font-family: system-ui, sans-serif; background: #f4f6f8; display: flex; justify-content: center; align-items: center; min-height: 100vh; margin: 0; }
        .card { background: #fff; padding: 28px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.08); width: 380px; }
        h1 { margin-top: 0; font-size: 22px; color: #1e293b; }
        label { display: block; margin: 12px 0 4px; font-weight: 600; font-size: 14px; }
        input { width: 100%; padding: 8px 10px; box-sizing: border-box; border: 1px solid #cbd5e1; border-radius: 4px; }
        button { margin-top: 16px; width: 100%; padding: 10px; background: #16a34a; color: #fff; border: none; border-radius: 4px; font-weight: 600; cursor: pointer; }
        .alert-error { background: #fee2e2; color: #b91c1c; padding: 10px; border-radius: 4px; margin-bottom: 12px; font-size: 14px; }
        .alert-success { background: #dcfce7; color: #15803d; padding: 10px; border-radius: 4px; margin-bottom: 12px; font-size: 14px; }
        .footer-link { margin-top: 14px; text-align: center; font-size: 14px; }
    </style>
</head>
<body>
<div class="card">
    <h1>Library Mini — Đăng ký</h1>

    <c:if test="${not empty error}">
        <div id="error-msg" class="alert-error">${error}</div>
    </c:if>
    <c:if test="${not empty success}">
        <div id="success-msg" class="alert-success">${success}</div>
    </c:if>

    <form id="register-form" method="post" action="${pageContext.request.contextPath}/register">
        <label for="username">Tên đăng nhập</label>
        <input id="username" name="username" type="text" value="${username}" required/>

        <label for="email">Email</label>
        <input id="email" name="email" type="email" value="${email}" required/>

        <label for="password">Mật khẩu</label>
        <input id="password" name="password" type="password" required/>

        <label for="confirmPassword">Xác nhận mật khẩu</label>
        <input id="confirmPassword" name="confirmPassword" type="password" required/>

        <button id="btn-register" type="submit">Đăng ký</button>
    </form>

    <div class="footer-link">
        Đã có tài khoản? <a id="link-login" href="${pageContext.request.contextPath}/login">Quay lại đăng nhập</a>
    </div>
</div>
</body>
</html>
