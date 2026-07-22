<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h4 class="mb-0">${pageTitle}</h4>
        <a href="${pageContext.request.contextPath}/batches" class="btn btn-outline-secondary">Back to List</a>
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
            <form action="${pageContext.request.contextPath}/batches" method="post" novalidate>

                <c:choose>
                    <c:when test="${batch.batchId > 0}">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="batchId" value="${batch.batchId}">
                    </c:when>
                    <c:otherwise>
                        <input type="hidden" name="action" value="create">
                    </c:otherwise>
                </c:choose>

                <div class="row g-3">

                    <div class="col-md-6">
                        <label for="batchName" class="form-label">Batch Name *</label>
                        <input type="text" class="form-control" id="batchName" name="batchName"
                               value="${batch.batchName}" maxlength="100" required>
                    </div>

                    <div class="col-md-6">
                        <label for="timing" class="form-label">Timing *</label>
                        <input type="text" class="form-control" id="timing" name="timing"
                               value="${batch.timing}" maxlength="50" placeholder="e.g. 9:00 AM - 11:00 AM" required>
                    </div>

                    <div class="col-md-6">
                        <label for="courseId" class="form-label">Course *</label>
                        <select class="form-select" id="courseId" name="courseId" required>
                            <option value="">-- Select Course --</option>
                            <c:forEach items="${courseOptions}" var="entry">
                                <option value="${entry.key}" ${batch.courseId == entry.key ? 'selected' : ''}>
                                    ${entry.value}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="col-md-6">
                        <label for="facultyId" class="form-label">Faculty *</label>
                        <select class="form-select" id="facultyId" name="facultyId" required>
                            <option value="">-- Select Faculty --</option>
                            <c:forEach items="${facultyOptions}" var="entry">
                                <option value="${entry.key}" ${batch.facultyId == entry.key ? 'selected' : ''}>
                                    ${entry.value}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="col-md-4">
                        <label for="startDate" class="form-label">Start Date *</label>
                        <input type="date" class="form-control" id="startDate" name="startDate"
                               value="${batch.startDate}" required>
                    </div>

                    <div class="col-md-4">
                        <label for="endDate" class="form-label">End Date *</label>
                        <input type="date" class="form-control" id="endDate" name="endDate"
                               value="${batch.endDate}" required>
                    </div>

                    <div class="col-md-4">
                        <label for="status" class="form-label">Status *</label>
                        <select class="form-select" id="status" name="status" required>
                            <option value="UPCOMING" ${batch.status == 'UPCOMING' ? 'selected' : ''}>Upcoming</option>
                            <option value="ONGOING" ${batch.status == 'ONGOING' ? 'selected' : ''}>Ongoing</option>
                            <option value="COMPLETED" ${batch.status == 'COMPLETED' ? 'selected' : ''}>Completed</option>
                            <option value="CANCELLED" ${batch.status == 'CANCELLED' ? 'selected' : ''}>Cancelled</option>
                        </select>
                    </div>

                </div>

                <div class="mt-4">
                    <button type="submit" class="btn btn-primary">Save Batch</button>
                    <a href="${pageContext.request.contextPath}/batches" class="btn btn-outline-secondary">Cancel</a>
                </div>

            </form>
        </div>
    </div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
