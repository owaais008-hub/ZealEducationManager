<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <!-- =========================================================
         ROW 1: Primary Stat Cards
         ========================================================= -->
    <div class="row g-4 mb-4">

        <div class="col-md-3">
            <div class="card scholarly-card bg-pastel-yellow">
                <div class="stat-header">
                    <i class="bi bi-people-fill"></i>
                    <span>Total Students</span>
                </div>
                <div class="stat-value">${totalCandidates != null ? totalCandidates : '0'}</div>
                <div class="stat-subtext">Registered candidates</div>
            </div>
        </div>

        <div class="col-md-3">
            <div class="card scholarly-card bg-pastel-pink">
                <div class="stat-header">
                    <i class="bi bi-person-badge-fill"></i>
                    <span>Active Faculty</span>
                </div>
                <div class="stat-value">${activeFaculty != null ? activeFaculty : '0'}</div>
                <div class="stat-subtext">Active instructors</div>
            </div>
        </div>

        <div class="col-md-3">
            <div class="card scholarly-card bg-pastel-purple">
                <div class="stat-header">
                    <i class="bi bi-calendar-event"></i>
                    <span>Ongoing Batches</span>
                </div>
                <div class="stat-value">${ongoingBatches != null ? ongoingBatches : '0'}</div>
                <div class="stat-subtext">Currently running</div>
            </div>
        </div>

        <div class="col-md-3">
            <div class="card scholarly-card bg-white-card">
                <div class="stat-header">
                    <i class="bi bi-chat-dots" style="color: var(--accent-blue);"></i>
                    <span class="text-muted">New Enquiries</span>
                </div>
                <div class="stat-value">${newEnquiries != null ? newEnquiries : '0'}</div>
                <div class="stat-subtext text-muted">Awaiting follow-up</div>
            </div>
        </div>

    </div>

    <!-- =========================================================
         ROW 2: Financial Summary Cards
         ========================================================= -->
    <h5 class="mb-3 text-muted fw-semibold" style="font-size:0.85rem; letter-spacing:0.05em; text-transform:uppercase;">Financial Overview</h5>
    <div class="row g-3 mb-4">

        <div class="col-md-3">
            <div class="card p-3 border-0" style="background:#f0fdf4; border-radius:16px;">
                <div class="d-flex align-items-center gap-2 mb-2">
                    <span style="background:#bbf7d0; width:36px; height:36px; border-radius:10px; display:flex; align-items:center; justify-content:center;">
                        <i class="bi bi-currency-rupee" style="color:#166534;"></i>
                    </span>
                    <span class="text-muted small">Fees Collected</span>
                </div>
                <div class="fw-bold" style="font-size:1.5rem; color:#166534;">
                    Rs. <fmt:formatNumber value="${financialSummary['feesCollected']}" pattern="#,##0.00"/>
                </div>
            </div>
        </div>

        <div class="col-md-3">
            <div class="card p-3 border-0" style="background:#fef2f2; border-radius:16px;">
                <div class="d-flex align-items-center gap-2 mb-2">
                    <span style="background:#fecaca; width:36px; height:36px; border-radius:10px; display:flex; align-items:center; justify-content:center;">
                        <i class="bi bi-exclamation-triangle-fill" style="color:#991b1b;"></i>
                    </span>
                    <span class="text-muted small">Outstanding Fees</span>
                </div>
                <div class="fw-bold" style="font-size:1.5rem; color:#991b1b;">
                    Rs. <fmt:formatNumber value="${financialSummary['totalOutstandingFee']}" pattern="#,##0.00"/>
                </div>
            </div>
        </div>

        <div class="col-md-3">
            <div class="card p-3 border-0" style="background:#fffbeb; border-radius:16px;">
                <div class="d-flex align-items-center gap-2 mb-2">
                    <span style="background:#fde68a; width:36px; height:36px; border-radius:10px; display:flex; align-items:center; justify-content:center;">
                        <i class="bi bi-tag-fill" style="color:#854d0e;"></i>
                    </span>
                    <span class="text-muted small">Total Discounts</span>
                </div>
                <div class="fw-bold" style="font-size:1.5rem; color:#854d0e;">
                    Rs. <fmt:formatNumber value="${financialSummary['totalDiscountGiven']}" pattern="#,##0.00"/>
                </div>
            </div>
        </div>

        <div class="col-md-3">
            <div class="card p-3 border-0" style="background:#eff6ff; border-radius:16px;">
                <div class="d-flex align-items-center gap-2 mb-2">
                    <span style="background:#bfdbfe; width:36px; height:36px; border-radius:10px; display:flex; align-items:center; justify-content:center;">
                        <i class="bi bi-award-fill" style="color:#1e40af;"></i>
                    </span>
                    <span class="text-muted small">Certificate Applicants</span>
                </div>
                <div class="fw-bold" style="font-size:1.5rem; color:#1e40af;">
                    ${certificateApplicants != null ? certificateApplicants : '0'}
                </div>
            </div>
        </div>

    </div>

    <!-- =========================================================
         ROW 3: Candidate Status + Batch Status tables
         ========================================================= -->
    <div class="row g-4 mb-4">

        <div class="col-md-6">
            <div class="card scholarly-card bg-white-card">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h6 class="fw-bold mb-0"><i class="bi bi-person-lines-fill me-2 text-primary"></i>Students by Status</h6>
                    <a href="${pageContext.request.contextPath}/candidates" class="btn btn-sm btn-outline-secondary">View All</a>
                </div>
                <div class="table-responsive">
                    <table class="table table-borderless mb-0">
                        <c:forEach items="${candidatesByStatus}" var="entry">
                            <tr>
                                <td>
                                    <c:choose>
                                        <c:when test="${entry.key == 'ACTIVE'}"><span class="badge-modern badge-success">${entry.key}</span></c:when>
                                        <c:when test="${entry.key == 'COMPLETED'}"><span class="badge-modern badge-primary">${entry.key}</span></c:when>
                                        <c:otherwise><span class="badge-modern badge-danger">${entry.key}</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end fw-bold">${entry.value}</td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty candidatesByStatus}">
                            <tr><td colspan="2" class="text-center text-muted py-3">No candidates yet.</td></tr>
                        </c:if>
                    </table>
                </div>
            </div>
        </div>

        <div class="col-md-6">
            <div class="card scholarly-card bg-white-card">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h6 class="fw-bold mb-0"><i class="bi bi-calendar3 me-2 text-success"></i>Batches by Status</h6>
                    <a href="${pageContext.request.contextPath}/batches" class="btn btn-sm btn-outline-secondary">View All</a>
                </div>
                <div class="table-responsive">
                    <table class="table table-borderless mb-0">
                        <c:forEach items="${batchesByStatus}" var="entry">
                            <tr>
                                <td>
                                    <c:choose>
                                        <c:when test="${entry.key == 'ONGOING'}"><span class="badge-modern badge-success">${entry.key}</span></c:when>
                                        <c:when test="${entry.key == 'UPCOMING'}"><span class="badge-modern badge-primary">${entry.key}</span></c:when>
                                        <c:when test="${entry.key == 'COMPLETED'}"><span class="badge-modern" style="background:#f3f4f6;color:#374151;">${entry.key}</span></c:when>
                                        <c:otherwise><span class="badge-modern badge-danger">${entry.key}</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end fw-bold">${entry.value}</td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty batchesByStatus}">
                            <tr><td colspan="2" class="text-center text-muted py-3">No batches yet.</td></tr>
                        </c:if>
                    </table>
                </div>
            </div>
        </div>

    </div>

    <!-- =========================================================
         ROW 4: Welcome Banner
         ========================================================= -->
    <div class="card scholarly-card bg-white-card">
        <div class="card-body p-2">
            <h5 class="card-title text-dark">Welcome, ${sessionScope.loggedInUser.username}</h5>
            <p class="text-muted mb-0 mt-2" style="font-size: 0.95rem; line-height: 1.6;">
                Logged in as <strong>${sessionScope.loggedInUser.role}</strong>.
                Use the sidebar to manage Students, Faculty, Batches, Courses, Exams, and Enquiries.
                Visit the <a href="${pageContext.request.contextPath}/reports" class="fw-semibold text-primary">Reports</a> section for detailed financial and student reports.
            </p>
        </div>
    </div>

</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />