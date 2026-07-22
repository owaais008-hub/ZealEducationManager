<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h4 class="mb-0">Enter Exam Results</h4>
            <small class="text-muted">
                <strong>${exam.examName}</strong> &mdash;
                Batch: ${exam.batchName} &mdash;
                Date: ${exam.examDate} &mdash;
                Passing Marks: ${exam.passingMarks} / ${exam.totalMarks}
            </small>
        </div>
        <a href="${pageContext.request.contextPath}/exams" class="btn btn-outline-secondary">
            <i class="bi bi-arrow-left"></i> Back to Exams
        </a>
    </div>

    <c:if test="${param.saved == '1'}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="bi bi-check-circle-fill me-2"></i>
            Results saved successfully!
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <c:choose>
        <c:when test="${empty results}">
            <div class="card">
                <div class="card-body text-center py-5 text-muted">
                    <i class="bi bi-people" style="font-size: 2.5rem;"></i>
                    <p class="mt-3 mb-0">No candidates are assigned to this exam's batch yet.</p>
                    <small>Assign candidates to batch <strong>${exam.batchName}</strong> first.</small>
                </div>
            </div>
        </c:when>
        <c:otherwise>
            <form action="${pageContext.request.contextPath}/exam-results" method="post" id="resultsForm">
                <input type="hidden" name="action"       value="save">
                <input type="hidden" name="examId"       value="${exam.examId}">
                <input type="hidden" name="passingMarks" value="${exam.passingMarks}">

                <div class="card">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <span><strong>${results.size()} Candidates</strong> in this batch</span>
                        <button type="submit" class="btn btn-primary btn-sm">
                            <i class="bi bi-save"></i> Save All Results
                        </button>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light">
                                <tr>
                                    <th>#</th>
                                    <th>Candidate Name</th>
                                    <th style="width:140px;">Marks Obtained<br><small class="text-muted fw-normal">Out of ${exam.totalMarks}</small></th>
                                    <th>Result</th>
                                    <th>Remarks</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${results}" var="r" varStatus="loop">
                                    <tr id="row-${loop.index}">
                                        <td>${loop.count}</td>
                                        <td>
                                            <strong>${r.candidateName}</strong>
                                            <input type="hidden" name="candidateId" value="${r.candidateId}">
                                        </td>
                                        <td>
                                            <input type="number" class="form-control form-control-sm marks-input"
                                                   name="marks"
                                                   id="marks-${loop.index}"
                                                   value="${r.marksObtained}"
                                                   min="0" max="${exam.totalMarks}"
                                                   data-index="${loop.index}"
                                                   data-passing="${exam.passingMarks}"
                                                   oninput="updateResult(this)">
                                        </td>
                                        <td>
                                            <span id="result-badge-${loop.index}" class="badge
                                                <c:choose>
                                                    <c:when test="${r.resultStatus == 'PASS'}">bg-success</c:when>
                                                    <c:when test="${r.resultStatus == 'FAIL'}">bg-danger</c:when>
                                                    <c:otherwise>bg-secondary</c:otherwise>
                                                </c:choose>">
                                                <c:choose>
                                                    <c:when test="${r.resultStatus == 'PASS'}">PASS</c:when>
                                                    <c:when test="${r.resultStatus == 'FAIL'}">FAIL</c:when>
                                                    <c:otherwise>Not Set</c:otherwise>
                                                </c:choose>
                                            </span>
                                        </td>
                                        <td>
                                            <input type="text" class="form-control form-control-sm"
                                                   name="remarks"
                                                   value="${r.remarks}"
                                                   placeholder="Optional remark"
                                                   maxlength="255">
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div class="card-footer text-end">
                        <button type="submit" class="btn btn-primary">
                            <i class="bi bi-save"></i> Save All Results
                        </button>
                        <a href="${pageContext.request.contextPath}/exams" class="btn btn-outline-secondary ms-2">Cancel</a>
                    </div>
                </div>
            </form>

            <script>
                function updateResult(input) {
                    var idx      = input.dataset.index;
                    var passing  = parseInt(input.dataset.passing);
                    var marks    = parseInt(input.value);
                    var badge    = document.getElementById('result-badge-' + idx);

                    if (isNaN(marks) || input.value === '') {
                        badge.className = 'badge bg-secondary';
                        badge.textContent = 'Not Set';
                    } else if (marks >= passing) {
                        badge.className = 'badge bg-success';
                        badge.textContent = 'PASS';
                    } else {
                        badge.className = 'badge bg-danger';
                        badge.textContent = 'FAIL';
                    }
                }
            </script>
        </c:otherwise>
    </c:choose>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
