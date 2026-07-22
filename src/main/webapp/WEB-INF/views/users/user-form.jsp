<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h4 class="mb-0">${pageTitle}</h4>
        <a href="${pageContext.request.contextPath}/users" class="btn btn-outline-secondary">Back to List</a>
    </div>

    <c:if test="${not empty errors}">
        <div class="alert alert-danger">
            <strong>Please fix the following:</strong>
            <ul class="mb-0">
                <c:forEach items="${errors}" var="error">
                    <li>${error}</li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <div class="card">
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/users" method="post" novalidate>

                <c:choose>
                    <c:when test="${user.userId > 0}">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="userId" value="${user.userId}">
                    </c:when>
                    <c:otherwise>
                        <input type="hidden" name="action" value="create">
                    </c:otherwise>
                </c:choose>

                <div class="row g-3">

                    <div class="col-md-6">
                        <label for="username" class="form-label">Username *</label>
                        <input type="text" class="form-control" id="username" name="username"
                               value="${user.username}" maxlength="50" required>
                    </div>

                    <div class="col-md-6">
                        <label for="fullName" class="form-label">Full Name *</label>
                        <input type="text" class="form-control" id="fullName" name="fullName"
                               value="${user.fullName}" maxlength="100" required>
                    </div>

                    <div class="col-md-6">
                        <label for="email" class="form-label">Email *</label>
                        <input type="email" class="form-control" id="email" name="email"
                               value="${user.email}" maxlength="100" required>
                    </div>

                    <div class="col-md-6">
                        <label for="password" class="form-label">
                            Password ${user.userId > 0 ? '(leave blank to keep current)' : '*'}
                        </label>
                        <input type="password" class="form-control" id="password" name="password"
                               minlength="6" ${user.userId > 0 ? '' : 'required'}>
                    </div>

                    <div class="col-md-6">
                        <label for="role" class="form-label">Role *</label>
                        <select class="form-select" id="role" name="role" required>
                            <option value="STAFF"  ${user.role == 'STAFF'  ? 'selected' : ''}>Staff</option>
                            <option value="ADMIN"  ${user.role == 'ADMIN'  ? 'selected' : ''}>Admin</option>
                        </select>
                    </div>

                    <div class="col-md-6">
                        <label for="status" class="form-label">Status *</label>
                        <select class="form-select" id="status" name="status" required>
                            <option value="ACTIVE"   ${user.status == 'ACTIVE'   ? 'selected' : ''}>Active</option>
                            <option value="INACTIVE" ${user.status == 'INACTIVE' ? 'selected' : ''}>Inactive</option>
                        </select>
                    </div>

                </div>

                <div class="mt-4">
                    <button type="submit" class="btn btn-primary">Save User</button>
                    <a href="${pageContext.request.contextPath}/users" class="btn btn-outline-secondary">Cancel</a>
                </div>

            </form>
        </div>
    </div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
