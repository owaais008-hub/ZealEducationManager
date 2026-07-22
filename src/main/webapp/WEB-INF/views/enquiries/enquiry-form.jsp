<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <h4 class="mb-0">${pageTitle}</h4>
        <a href="${pageContext.request.contextPath}/enquiries" class="btn btn-outline-secondary">Back to List</a>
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
            <form action="${pageContext.request.contextPath}/enquiries" method="post" novalidate>

                <c:choose>
                    <c:when test="${enquiry.enquiryId > 0}">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="enquiryId" value="${enquiry.enquiryId}">
                    </c:when>
                    <c:otherwise>
                        <input type="hidden" name="action" value="create">
                    </c:otherwise>
                </c:choose>

                <div class="row g-3">

                    <div class="col-md-6">
                        <label for="fullName" class="form-label">Full Name *</label>
                        <input type="text" class="form-control" id="fullName" name="fullName"
                               value="${enquiry.fullName}" maxlength="100" required>
                    </div>

                    <div class="col-md-6">
                        <label for="email" class="form-label">Email *</label>
                        <input type="email" class="form-control" id="email" name="email"
                               value="${enquiry.email}" maxlength="100" required>
                    </div>

                    <div class="col-md-6">
                        <label for="phone" class="form-label">Phone *</label>
                        <input type="tel" class="form-control" id="phone" name="phone"
                               value="${enquiry.phone}" maxlength="11" minlength="11" pattern="[0-9]{11}" placeholder="11-digit mobile number (e.g. 03001234567)" required>
                    </div>

                    <div class="col-md-6">
                        <label for="courseInterestedId" class="form-label">Course Interested</label>
                        <select class="form-select" id="courseInterestedId" name="courseInterestedId">
                            <option value="">-- Not specified --</option>
                            <c:forEach items="${courseOptions}" var="entry">
                                <option value="${entry.key}" ${enquiry.courseInterestedId == entry.key ? 'selected' : ''}>
                                    ${entry.value}
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="col-md-6">
                        <label for="followUpDate" class="form-label">Follow-up Date</label>
                        <input type="date" class="form-control" id="followUpDate" name="followUpDate"
                               value="${enquiry.followUpDate}">
                    </div>

                    <div class="col-md-6">
                        <label for="status" class="form-label">Status *</label>
                        <select class="form-select" id="status" name="status" required>
                            <option value="NEW" ${enquiry.status == 'NEW' ? 'selected' : ''}>New</option>
                            <option value="IN_PROGRESS" ${enquiry.status == 'IN_PROGRESS' ? 'selected' : ''}>In Progress</option>
                            <option value="CONVERTED" ${enquiry.status == 'CONVERTED' ? 'selected' : ''}>Converted</option>
                            <option value="CLOSED" ${enquiry.status == 'CLOSED' ? 'selected' : ''}>Closed</option>
                        </select>
                    </div>

                    <div class="col-12">
                        <label for="message" class="form-label">Message</label>
                        <textarea class="form-control" id="message" name="message" rows="3" maxlength="1000">${enquiry.message}</textarea>
                    </div>

                </div>

                <div class="mt-4">
                    <button type="submit" class="btn btn-primary">Save Enquiry</button>
                    <a href="${pageContext.request.contextPath}/enquiries" class="btn btn-outline-secondary">Cancel</a>
                </div>

            </form>
        </div>
    </div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
