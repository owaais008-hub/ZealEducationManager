<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h4 class="mb-0">${pageTitle}</h4>
        <a href="${pageContext.request.contextPath}/courses" class="btn btn-outline-secondary">Back to List</a>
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
            <form action="${pageContext.request.contextPath}/courses" method="post" novalidate>

                <c:choose>
                    <c:when test="${course.courseId > 0}">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="courseId" value="${course.courseId}">
                    </c:when>
                    <c:otherwise>
                        <input type="hidden" name="action" value="create">
                    </c:otherwise>
                </c:choose>

                <div class="row g-3">

                    <div class="col-md-4">
                        <label for="courseCode" class="form-label">Course Code *</label>
                        <input type="text" class="form-control" id="courseCode" name="courseCode"
                               value="${course.courseCode}" maxlength="20" placeholder="e.g. JAVA101" required>
                    </div>

                    <div class="col-md-8">
                        <label for="courseName" class="form-label">Course Name *</label>
                        <input type="text" class="form-control" id="courseName" name="courseName"
                               value="${course.courseName}" maxlength="150" required>
                    </div>

                    <div class="col-md-4">
                        <label for="durationMonths" class="form-label">Duration (months) *</label>
                        <input type="number" min="1" class="form-control" id="durationMonths" name="durationMonths"
                               value="${course.durationMonths}" required>
                    </div>

                    <div class="col-md-4">
                        <label for="fees" class="form-label">Fees (Rs.) *</label>
                        <input type="number" min="0" step="0.01" class="form-control" id="fees" name="fees"
                               value="${course.fees}" required>
                    </div>

                    <div class="col-md-4">
                        <label for="status" class="form-label">Status *</label>
                        <select class="form-select" id="status" name="status" required>
                            <option value="ACTIVE" ${course.status == 'ACTIVE' ? 'selected' : ''}>Active</option>
                            <option value="INACTIVE" ${course.status == 'INACTIVE' ? 'selected' : ''}>Inactive</option>
                        </select>
                    </div>

                    <div class="col-12">
                        <label for="description" class="form-label">Description</label>
                        <textarea class="form-control" id="description" name="description" rows="3">${course.description}</textarea>
                    </div>

                </div>

                <div class="mt-4">
                    <button type="submit" class="btn btn-primary">Save Course</button>
                    <a href="${pageContext.request.contextPath}/courses" class="btn btn-outline-secondary">Cancel</a>
                </div>

            </form>
        </div>
    </div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
