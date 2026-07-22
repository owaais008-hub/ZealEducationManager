<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h4 class="mb-0">${pageTitle}</h4>
        <a href="${pageContext.request.contextPath}/faculty" class="btn btn-outline-secondary">Back to List</a>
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
            <form action="${pageContext.request.contextPath}/faculty" method="post" novalidate>

                <c:choose>
                    <c:when test="${faculty.facultyId > 0}">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="facultyId" value="${faculty.facultyId}">
                    </c:when>
                    <c:otherwise>
                        <input type="hidden" name="action" value="create">
                    </c:otherwise>
                </c:choose>

                <div class="row g-3">

                    <div class="col-md-6">
                        <label for="fullName" class="form-label">Full Name *</label>
                        <input type="text" class="form-control" id="fullName" name="fullName"
                               value="${faculty.fullName}" maxlength="100" required>
                    </div>

                    <div class="col-md-6">
                        <label for="email" class="form-label">Email *</label>
                        <input type="email" class="form-control" id="email" name="email"
                               value="${faculty.email}" maxlength="100" required>
                    </div>

                    <div class="col-md-6">
                        <label for="phone" class="form-label">Phone *</label>
                        <input type="tel" class="form-control" id="phone" name="phone"
                               value="${faculty.phone}" maxlength="11" minlength="11" pattern="[0-9]{11}" placeholder="11-digit mobile number (e.g. 03001234567)" required>
                    </div>

                    <div class="col-md-6">
                        <label for="joiningDate" class="form-label">Joining Date *</label>
                        <input type="date" class="form-control" id="joiningDate" name="joiningDate"
                               value="${faculty.joiningDate}" required>
                    </div>

                    <div class="col-md-6">
                        <label for="qualification" class="form-label">Qualification</label>
                        <input type="text" class="form-control" id="qualification" name="qualification"
                               value="${faculty.qualification}" maxlength="150">
                    </div>

                    <div class="col-md-6">
                        <label for="specialization" class="form-label">Specialization</label>
                        <input type="text" class="form-control" id="specialization" name="specialization"
                               value="${faculty.specialization}" maxlength="150">
                    </div>

                    <div class="col-md-4">
                        <label for="status" class="form-label">Status *</label>
                        <select class="form-select" id="status" name="status" required>
                            <option value="ACTIVE" ${faculty.status == 'ACTIVE' ? 'selected' : ''}>Active</option>
                            <option value="INACTIVE" ${faculty.status == 'INACTIVE' ? 'selected' : ''}>Inactive</option>
                        </select>
                    </div>

                </div>

                <div class="mt-4">
                    <button type="submit" class="btn btn-primary">Save Faculty</button>
                    <a href="${pageContext.request.contextPath}/faculty" class="btn btn-outline-secondary">Cancel</a>
                </div>

            </form>
        </div>
    </div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
