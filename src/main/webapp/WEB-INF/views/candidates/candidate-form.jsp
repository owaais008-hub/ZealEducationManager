<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h4 class="mb-0">${pageTitle}</h4>
        <a href="${pageContext.request.contextPath}/candidates" class="btn btn-outline-secondary">Back to List</a>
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
            <form action="${pageContext.request.contextPath}/candidates" method="post" novalidate>

                <c:choose>
                    <c:when test="${candidate.candidateId > 0}">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="candidateId" value="${candidate.candidateId}">
                    </c:when>
                    <c:otherwise>
                        <input type="hidden" name="action" value="create">
                    </c:otherwise>
                </c:choose>

                <div class="row g-3">

                    <div class="col-md-6">
                        <label for="fullName" class="form-label">Full Name *</label>
                        <input type="text" class="form-control" id="fullName" name="fullName"
                               value="${candidate.fullName}" maxlength="100" required>
                    </div>

                    <div class="col-md-6">
                        <label for="email" class="form-label">Email *</label>
                        <input type="email" class="form-control" id="email" name="email"
                               value="${candidate.email}" maxlength="100" required>
                    </div>

                    <div class="col-md-6">
                        <label for="phone" class="form-label">Phone *</label>
                        <input type="tel" class="form-control" id="phone" name="phone"
                               value="${candidate.phone}" maxlength="11" minlength="11" pattern="[0-9]{11}" placeholder="11-digit mobile number (e.g. 03001234567)" required>
                    </div>

                    <div class="col-md-6">
                        <label for="dob" class="form-label">Date of Birth *</label>
                        <input type="date" class="form-control" id="dob" name="dob"
                               value="${candidate.dob}" required>
                    </div>

                    <div class="col-md-4">
                        <label for="gender" class="form-label">Gender *</label>
                        <select class="form-select" id="gender" name="gender" required>
                            <option value="">-- Select --</option>
                            <option value="MALE" ${candidate.gender == 'MALE' ? 'selected' : ''}>Male</option>
                            <option value="FEMALE" ${candidate.gender == 'FEMALE' ? 'selected' : ''}>Female</option>
                            <option value="OTHER" ${candidate.gender == 'OTHER' ? 'selected' : ''}>Other</option>
                        </select>
                    </div>

                    <div class="col-md-4">
                        <label for="courseId" class="form-label">Course *</label>
                        <select class="form-select" id="courseId" name="courseId" required>
                            <option value="">-- Select Course --</option>
                            <c:forEach items="${courseOptions}" var="entry">
                                <option value="${entry.key}" ${candidate.courseId == entry.key ? 'selected' : ''}>
                                    ${entry.value}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="col-md-4">
                        <label for="batchId" class="form-label">Batch</label>
                        <select class="form-select" id="batchId" name="batchId">
                            <option value="">-- Unassigned --</option>
                            <c:forEach items="${batchOptions}" var="entry">
                                <option value="${entry.key}" ${candidate.batchId == entry.key ? 'selected' : ''}>
                                    ${entry.value}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="col-12">
                        <label for="address" class="form-label">Address</label>
                        <textarea class="form-control" id="address" name="address" rows="2" maxlength="255">${candidate.address}</textarea>
                    </div>
                    <div class="col-12 mt-4">
                        <h5>Financial & Administrative Details</h5>
                        <hr>
                    </div>

                    <div class="col-md-3">
                        <label for="outstandingFee" class="form-label">Outstanding Fee</label>
                        <input type="number" step="0.01" class="form-control" id="outstandingFee" name="outstandingFee" value="${candidate.outstandingFee}">
                    </div>

                    <div class="col-md-3">
                        <label for="installmentsPaid" class="form-label">Installments Paid</label>
                        <input type="number" class="form-control" id="installmentsPaid" name="installmentsPaid" value="${candidate.installmentsPaid}">
                    </div>

                    <div class="col-md-3">
                        <label for="discountGiven" class="form-label">Discount Given</label>
                        <input type="number" step="0.01" class="form-control" id="discountGiven" name="discountGiven" value="${candidate.discountGiven}">
                    </div>

                    <div class="col-md-3">
                        <label for="paymentMode" class="form-label">Payment Mode</label>
                        <input type="text" class="form-control" id="paymentMode" name="paymentMode" value="${candidate.paymentMode}" placeholder="e.g. Cash, Card">
                    </div>

                    <div class="col-md-6">
                        <label for="fineDetails" class="form-label">Fine Details</label>
                        <input type="text" class="form-control" id="fineDetails" name="fineDetails" value="${candidate.fineDetails}">
                    </div>

                    <div class="col-md-6">
                        <label for="materialIssued" class="form-label">Material Issued</label>
                        <input type="text" class="form-control" id="materialIssued" name="materialIssued" value="${candidate.materialIssued}">
                    </div>

                    <div class="col-md-6">
                        <label for="breakOfStudent" class="form-label">Break Details</label>
                        <input type="text" class="form-control" id="breakOfStudent" name="breakOfStudent" value="${candidate.breakOfStudent}">
                    </div>

                    <div class="col-md-6">
                        <label for="hoursWorked" class="form-label">Hours Worked</label>
                        <input type="number" class="form-control" id="hoursWorked" name="hoursWorked" value="${candidate.hoursWorked}">
                    </div>

                    <div class="col-12">
                        <label for="commentsSuggestions" class="form-label">Comments & Suggestions</label>
                        <textarea class="form-control" id="commentsSuggestions" name="commentsSuggestions" rows="2" maxlength="500">${candidate.commentsSuggestions}</textarea>
                    </div>

                    <div class="col-md-2 d-flex align-items-center mt-4 pt-2">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" id="appliedForCertificate" name="appliedForCertificate" ${candidate.appliedForCertificate ? 'checked' : ''}>
                            <label class="form-check-label" for="appliedForCertificate">
                                Applied for Certificate
                            </label>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <label for="status" class="form-label">Status *</label>
                        <select class="form-select" id="status" name="status" required>
                            <option value="ACTIVE" ${candidate.status == 'ACTIVE' ? 'selected' : ''}>Active</option>
                            <option value="COMPLETED" ${candidate.status == 'COMPLETED' ? 'selected' : ''}>Completed</option>
                            <option value="DROPPED" ${candidate.status == 'DROPPED' ? 'selected' : ''}>Dropped</option>
                        </select>
                    </div>

                </div>

                <div class="mt-4">
                    <button type="submit" class="btn btn-primary">Save Candidate</button>
                    <a href="${pageContext.request.contextPath}/candidates" class="btn btn-outline-secondary">Cancel</a>
                </div>

            </form>
        </div>
    </div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
