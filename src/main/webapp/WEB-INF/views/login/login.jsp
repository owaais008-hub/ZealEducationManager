<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Zeal Education Manager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css?v=4" rel="stylesheet">

</head>
<body>

<div class="login-split">
    <!-- Left Side: Form -->
    <div class="login-left">
        <h1>Login</h1>
        <p>Enter your account details</p>

        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger py-2">
                ${errorMessage}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post" class="login-form" novalidate>
            <div class="mb-3">
                <label for="username">Username</label>
                <input type="text" class="form-control" id="username" name="username"
                       value="${not empty submittedUsername ? submittedUsername : ''}" required autofocus>
            </div>
            <div class="mb-3">
                <label for="password">Password</label>
                <input type="password" class="form-control" id="password" name="password" required>
            </div>
            
            <a href="#" class="forgot-link">Forgot Password?</a>
            
            <button type="submit" class="btn btn-login">Login</button>
            
            <div class="text-center mt-4">
                <span style="font-size: 0.85rem; color: #6b7280;">Don't have an account? <a href="#" style="color: #4f46e5; text-decoration: none; font-weight: 600;">SignUp</a></span>
            </div>
        </form>
    </div>

    <!-- Right Side: Illustration & Welcome -->
    <div class="login-right">
        <!-- Illustration from AI -->
        <img src="${pageContext.request.contextPath}/assets/images/modern-login-blend.png" 
             alt="Students Portal" class="login-illustration" style="opacity: 0.95; mix-blend-mode: multiply; filter: contrast(1.1);">
        
        <h2>Welcome <span style="font-size: 1.5rem; font-weight: 500;">to Student Portal</span></h2>
        <p>Login to access your account</p>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
