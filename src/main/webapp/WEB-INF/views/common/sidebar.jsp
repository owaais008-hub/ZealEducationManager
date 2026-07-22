<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%--
    sidebar.jsp
    -----------------------------------------------------------------
    Shared left navigation menu included on every protected page.
    The "activePage" request attribute (set by each controller
    Servlet) determines which link receives the "active" CSS class,
    driven entirely through EL - no scriptlets.
    -----------------------------------------------------------------
--%>
<div class="zeal-sidebar">
    <div class="brand">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        Scholarly
    </div>

    <div class="menu-label">Main Menu</div>

    <ul class="nav flex-column mb-auto">
        <li class="nav-item">
            <a class="nav-link ${activePage == 'dashboard' ? 'active' : ''}" href="${pageContext.request.contextPath}/dashboard">
               <i class="bi bi-grid-1x2"></i> Dashboard
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${activePage == 'candidates' ? 'active' : ''}" href="${pageContext.request.contextPath}/candidates">
               <i class="bi bi-person"></i> Students
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${activePage == 'faculty' ? 'active' : ''}" href="${pageContext.request.contextPath}/faculty">
               <i class="bi bi-person-badge"></i> Faculty
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${activePage == 'courses' ? 'active' : ''}" href="${pageContext.request.contextPath}/courses">
               <i class="bi bi-book"></i> Courses
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${activePage == 'batches' ? 'active' : ''}" href="${pageContext.request.contextPath}/batches">
               <i class="bi bi-calendar3"></i> Batches
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${activePage == 'exams' ? 'active' : ''}" href="${pageContext.request.contextPath}/exams">
               <i class="bi bi-journal-check"></i> Exams
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${activePage == 'enquiries' ? 'active' : ''}" href="${pageContext.request.contextPath}/enquiries">
               <i class="bi bi-chat-left-dots"></i> Enquiries
            </a>
        </li>
        <li class="nav-item">
            <a class="nav-link ${activePage == 'reports' ? 'active' : ''}" href="${pageContext.request.contextPath}/reports">
               <i class="bi bi-bar-chart-line"></i> Report
            </a>
        </li>
        <c:if test="${sessionScope.loggedInUser.role == 'ADMIN'}">
            <li class="nav-item">
                <a class="nav-link ${activePage == 'users' ? 'active' : ''}" href="${pageContext.request.contextPath}/users">
                   <i class="bi bi-people"></i> Users
                </a>
            </li>
        </c:if>
    </ul>

    <div class="sidebar-quick-add">
        <div class="d-flex justify-content-center mb-3">
            <img src="https://ui-avatars.com/api/?name=Add&background=random" alt="Add" width="40" height="40" class="rounded-circle" style="border: 2px solid white; margin-left: -10px;">
            <img src="https://ui-avatars.com/api/?name=New&background=random" alt="New" width="40" height="40" class="rounded-circle" style="border: 2px solid white; margin-left: -10px;">
        </div>
        <p>Quick Add New Students</p>
        <a href="${pageContext.request.contextPath}/candidates?action=new" class="btn btn-dark-rounded">
            + Add Student
        </a>
    </div>

    <div class="mt-4">
        <a href="#" class="nav-link"><i class="bi bi-question-circle"></i> Help Center</a>
        <a href="#" class="nav-link"><i class="bi bi-gear"></i> Settings</a>
        <a href="${pageContext.request.contextPath}/logout" class="nav-link mt-3"><i class="bi bi-box-arrow-left"></i> Sign Out</a>
    </div>
</div>
