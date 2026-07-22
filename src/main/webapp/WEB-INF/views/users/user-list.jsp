<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h4 class="mb-0">User Management</h4>
            <small class="text-muted">${users.size()} system user(s)</small>
        </div>
        <a href="${pageContext.request.contextPath}/users?action=new" class="btn btn-primary">
            + Add User
        </a>
    </div>

    <c:if test="${param.error == 'selfdelete'}">
        <div class="alert alert-warning alert-dismissible fade show">
            <i class="bi bi-exclamation-triangle-fill me-2"></i>
            You cannot delete your own account.
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <div class="card">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>#</th>
                        <th>Username</th>
                        <th>Full Name</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Status</th>
                        <th class="text-end">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty users}">
                            <tr>
                                <td colspan="7" class="text-center text-muted py-4">No users found.</td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach items="${users}" var="u">
                                <tr>
                                    <td>${u.userId}</td>
                                    <td><strong>${u.username}</strong></td>
                                    <td>${not empty u.fullName ? u.fullName : '—'}</td>
                                    <td>${not empty u.email ? u.email : '—'}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${u.role == 'ADMIN'}">
                                                <span class="badge bg-primary">Admin</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-secondary">Staff</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${u.status == 'ACTIVE'}">
                                                <span class="badge bg-success">Active</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-danger">Inactive</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-end table-actions">
                                        <a href="${pageContext.request.contextPath}/users?action=edit&id=${u.userId}"
                                           class="btn btn-sm btn-outline-primary">Edit</a>
                                        <c:if test="${sessionScope.loggedInUser.userId != u.userId}">
                                            <form action="${pageContext.request.contextPath}/users" method="post"
                                                  class="d-inline" onsubmit="return confirmDelete('${u.username}')">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="id" value="${u.userId}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger">Delete</button>
                                            </form>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
