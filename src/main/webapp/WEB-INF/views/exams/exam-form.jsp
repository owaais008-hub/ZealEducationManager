<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h4 class="mb-0">${pageTitle}</h4>
        <a href="${pageContext.request.contextPath}/exams" class="btn btn-outline-secondary">Back to List</a>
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
            <form action="${pageContext.request.contextPath}/exams" method="post" novalidate>

                <c:choose>
                    <c:when test="${exam.examId > 0}">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="examId" value="${exam.examId}">
                    </c:when>
                    <c:otherwise>
                        <input type="hidden" name="action" value="create">
                    </c:otherwise>
                </c:choose>

                <div class="row g-3">

                    <div class="col-md-6">
                        <label for="examName" class="form-label">Exam Name *</label>
                        <input type="text" class="form-control" id="examName" name="examName"
                               value="${exam.examName}" maxlength="150" required>
                    </div>

                    <div class="col-md-6">
                        <label for="batchId" class="form-label">Batch *</label>
                        <select class="form-select" id="batchId" name="batchId" required>
                            <option value="">-- Select Batch --</option>
                            <c:forEach items="${batchOptions}" var="entry">
                                <option value="${entry.key}" ${exam.batchId == entry.key ? 'selected' : ''}>
                                    ${entry.value}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="col-md-4">
                        <label for="examDate" class="form-label">Exam Date *</label>
                        <input type="date" class="form-control" id="examDate" name="examDate"
                               value="${exam.examDate}" required>
                    </div>

                    <div class="col-md-4">
                        <label for="totalMarks" class="form-label">Total Marks *</label>
                        <input type="number" min="1" class="form-control" id="totalMarks" name="totalMarks"
                               value="${exam.totalMarks}" required>
                    </div>

                    <div class="col-md-4">
                        <label for="passingMarks" class="form-label">Passing Marks *</label>
                        <input type="number" min="1" class="form-control" id="passingMarks" name="passingMarks"
                               value="${exam.passingMarks}" required>
                    </div>

                    <div class="col-md-4">
                        <label for="status" class="form-label">Status *</label>
                        <select class="form-select" id="status" name="status" required>
                            <option value="SCHEDULED" ${exam.status == 'SCHEDULED' ? 'selected' : ''}>Scheduled</option>
                            <option value="COMPLETED" ${exam.status == 'COMPLETED' ? 'selected' : ''}>Completed</option>
                            <option value="CANCELLED" ${exam.status == 'CANCELLED' ? 'selected' : ''}>Cancelled</option>
                        </select>
                    </div>

                </div>

                <div class="mt-4">
                    <button type="submit" class="btn btn-primary">Save Exam</button>
                    <a href="${pageContext.request.contextPath}/exams" class="btn btn-outline-secondary">Cancel</a>
                </div>

            </form>
        </div>
    </div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
