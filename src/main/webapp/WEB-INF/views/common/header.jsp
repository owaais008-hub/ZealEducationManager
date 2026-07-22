<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <%-- header.jsp ----------------------------------------------------------------- Shared HTML document head +
            topbar, included at the top of every protected page (dashboard and, later, every module page). Centralizes
            the Bootstrap 5 CDN link, custom stylesheet, and the topbar showing the logged-in user's info and a logout
            link. Expects the including page to have set a "pageTitle" request attribute; falls back to a default title
            if it has not. ----------------------------------------------------------------- --%>
            <!DOCTYPE html>
            <html lang="en">

            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>${not empty pageTitle ? pageTitle : 'Zeal Education Manager'} - Zeal Education Manager</title>
                <!-- Google Fonts: Inter -->
                <link rel="preconnect" href="https://fonts.googleapis.com">
                <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
                <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap"
                    rel="stylesheet">
                <!-- Bootstrap 5 CSS -->
                <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
                <!-- Bootstrap Icons -->
                <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css"
                    rel="stylesheet">
                <!-- Custom Theme CSS -->
                <link href="${pageContext.request.contextPath}/assets/css/style.css?v=6" rel="stylesheet">
            </head>

            <body>

                <div class="zeal-topbar animate-fade-in-up">
                    <div class="d-flex align-items-center gap-4">
                        <h4 class="mb-0 text-dark">${not empty pageTitle ? pageTitle : 'Dashboard'}</h4>
                        <div class="topbar-search d-none d-md-flex">
                            <i class="bi bi-search"></i>
                            <input type="text" placeholder="Search here...">
                        </div>
                    </div>
                    <div class="topbar-profile">
                        <button class="btn border-0 p-2 position-relative" style="background: #f3f4f6; border-radius: 50%; width: 40px; height: 40px; display: flex; align-items: center; justify-content: center;">
                            <i class="bi bi-bell" style="font-size: 1.1rem; color: var(--text-main);"></i>
                            <span class="position-absolute top-0 start-100 translate-middle p-1 bg-danger border border-light rounded-circle" style="margin-top: 8px; margin-left: -8px;"></span>
                        </button>
                        <c:if test="${not empty sessionScope.loggedInUser}">
                            <div class="profile-pill">
                                <div class="avatar">
                                    ${sessionScope.loggedInUser.username.substring(0,1).toUpperCase()}
                                </div>
                                <div class="d-none d-sm-block text-start">
                                    <div style="line-height: 1.2;">${sessionScope.loggedInUser.username}</div>
                                    <small class="text-muted" style="font-size: 0.75rem; font-weight: 500; text-transform: capitalize;">${sessionScope.loggedInUser.role}</small>
                                </div>
                            </div>
                        </c:if>
                    </div>
                </div>