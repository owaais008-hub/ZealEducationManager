<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <style>
        @media print {
            .zeal-sidebar, .zeal-topbar, .no-print, .nav-tabs, button, .btn {
                display: none !important;
            }
            .zeal-content {
                margin-left: 0 !important;
                padding: 0 !important;
                width: 100% !important;
            }
            .card {
                border: 1px solid #dee2e6 !important;
                break-inside: avoid;
                margin-bottom: 20px !important;
            }
            .tab-content > .tab-pane {
                display: block !important;
                opacity: 1 !important;
                visibility: visible !important;
            }
        }
    </style>

    <div class="d-flex justify-content-between align-items-center mb-4 no-print">
        <div>
            <h4 class="fw-bold mb-0">Reports</h4>
            <p class="text-muted small mb-0">Comprehensive institute reporting dashboard</p>
        </div>
        <button onclick="window.print()" class="btn btn-outline-primary">
            <i class="bi bi-printer"></i> Print Report
        </button>
    </div>

    <!-- =========================================================
         ROW 1: Summary Header Cards
         ========================================================= -->
    <div class="row g-3 mb-4">
        <div class="col-md-3">
            <div class="card p-3 border-0" style="background:#f0fdf4; border-radius:16px;">
                <div class="d-flex align-items-center gap-2 mb-1">
                    <i class="bi bi-currency-rupee fs-4" style="color:#166534;"></i>
                    <span class="text-muted small">Fees Collected</span>
                </div>
                <div class="fw-bold fs-5" style="color:#166534;">
                    Rs. <fmt:formatNumber value="${financialSummary['feesCollected']}" pattern="#,##0.00"/>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card p-3 border-0" style="background:#fef2f2; border-radius:16px;">
                <div class="d-flex align-items-center gap-2 mb-1">
                    <i class="bi bi-exclamation-triangle-fill fs-4" style="color:#991b1b;"></i>
                    <span class="text-muted small">Outstanding Fees</span>
                </div>
                <div class="fw-bold fs-5" style="color:#991b1b;">
                    Rs. <fmt:formatNumber value="${financialSummary['totalOutstandingFee']}" pattern="#,##0.00"/>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card p-3 border-0" style="background:#faf5ff; border-radius:16px;">
                <div class="d-flex align-items-center gap-2 mb-1">
                    <i class="bi bi-people-fill fs-4" style="color:#5b21b6;"></i>
                    <span class="text-muted small">Total Students</span>
                </div>
                <div class="fw-bold fs-5" style="color:#5b21b6;">${summaryCounts['candidates']}</div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card p-3 border-0" style="background:#fffbeb; border-radius:16px;">
                <div class="d-flex align-items-center gap-2 mb-1">
                    <i class="bi bi-calendar3 fs-4" style="color:#854d0e;"></i>
                    <span class="text-muted small">Ongoing Batches</span>
                </div>
                <div class="fw-bold fs-5" style="color:#854d0e;">${summaryCounts['ongoingBatches']}</div>
            </div>
        </div>
    </div>

    <!-- =========================================================
         TABS
         ========================================================= -->
    <ul class="nav nav-tabs mb-4" id="reportTabs" role="tablist">
        <li class="nav-item"><a class="nav-link active" data-bs-toggle="tab" href="#tab-students">&#127891; Student Reports</a></li>
        <li class="nav-item"><a class="nav-link" data-bs-toggle="tab" href="#tab-financial">&#128200; Financial Reports</a></li>
        <li class="nav-item"><a class="nav-link" data-bs-toggle="tab" href="#tab-batch">&#128197; Batch Reports</a></li>
        <li class="nav-item"><a class="nav-link" data-bs-toggle="tab" href="#tab-exam">&#128203; Exam Reports</a></li>
        <li class="nav-item"><a class="nav-link" data-bs-toggle="tab" href="#tab-enquiry">&#128172; Enquiry Reports</a></li>
    </ul>

    <div class="tab-content">

        <!-- ===================== STUDENT REPORTS ===================== -->
        <div class="tab-pane fade show active" id="tab-students">
            <div class="row g-4">

                <!-- Month-wise registrations -->
                <div class="col-md-6">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">
                            &#128197; Candidates Registered Month-wise (Last 12 Months)
                        </div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light"><tr><th>Month</th><th class="text-end">Candidates</th></tr></thead>
                                <tbody>
                                    <c:forEach items="${candidatesByMonth}" var="e">
                                        <tr><td>${e.key}</td><td class="text-end fw-semibold">${e.value}</td></tr>
                                    </c:forEach>
                                    <c:if test="${empty candidatesByMonth}">
                                        <tr><td colspan="2" class="text-center text-muted py-3">No data available.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <!-- Year-wise registrations -->
                <div class="col-md-6">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">
                            &#128197; Candidates Registered Year-wise
                        </div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light"><tr><th>Year</th><th class="text-end">Candidates</th></tr></thead>
                                <tbody>
                                    <c:forEach items="${candidatesByYear}" var="e">
                                        <tr><td>${e.key}</td><td class="text-end fw-semibold">${e.value}</td></tr>
                                    </c:forEach>
                                    <c:if test="${empty candidatesByYear}">
                                        <tr><td colspan="2" class="text-center text-muted py-3">No data available.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <!-- By Course & By Status side by side -->
                <div class="col-md-6">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">&#128218; Candidates by Course</div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light"><tr><th>Course</th><th class="text-end">Count</th></tr></thead>
                                <tbody>
                                    <c:forEach items="${candidatesByCourse}" var="e">
                                        <tr><td>${e.key}</td><td class="text-end fw-semibold">${e.value}</td></tr>
                                    </c:forEach>
                                    <c:if test="${empty candidatesByCourse}">
                                        <tr><td colspan="2" class="text-center text-muted py-3">No data.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <div class="col-md-6">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">&#128101; Candidates by Status</div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light"><tr><th>Status</th><th class="text-end">Count</th></tr></thead>
                                <tbody>
                                    <c:forEach items="${candidatesByStatus}" var="e">
                                        <tr>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${e.key == 'ACTIVE'}"><span class="badge-modern badge-success">${e.key}</span></c:when>
                                                    <c:when test="${e.key == 'COMPLETED'}"><span class="badge-modern badge-primary">${e.key}</span></c:when>
                                                    <c:otherwise><span class="badge-modern badge-danger">${e.key}</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end fw-semibold">${e.value}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty candidatesByStatus}">
                                        <tr><td colspan="2" class="text-center text-muted py-3">No data.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <!-- By Batch -->
                <div class="col-md-6">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">&#128203; Candidates by Batch</div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light"><tr><th>Batch</th><th class="text-end">Count</th></tr></thead>
                                <tbody>
                                    <c:forEach items="${candidatesByBatch}" var="e">
                                        <tr><td>${e.key}</td><td class="text-end fw-semibold">${e.value}</td></tr>
                                    </c:forEach>
                                    <c:if test="${empty candidatesByBatch}">
                                        <tr><td colspan="2" class="text-center text-muted py-3">No data.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <!-- Certificate Applicants -->
                <div class="col-md-6">
                    <div class="card border-0 shadow-sm h-100 p-4 d-flex flex-column justify-content-center align-items-center text-center">
                        <i class="bi bi-award-fill" style="font-size:3rem; color:#4f46e5;"></i>
                        <div class="fw-bold mt-3" style="font-size:2.5rem;">${certificateApplicants}</div>
                        <div class="text-muted">Candidates applied for Certificate</div>
                    </div>
                </div>

            </div>
        </div>

        <!-- ===================== FINANCIAL REPORTS ===================== -->
        <div class="tab-pane fade" id="tab-financial">
            <div class="row g-4">

                <!-- Financial Summary -->
                <div class="col-12">
                    <div class="row g-3">
                        <div class="col-md-4">
                            <div class="card border-0 p-3 text-center" style="background:#f0fdf4; border-radius:14px;">
                                <div class="text-muted small mb-1">Total Course Fees (All Students)</div>
                                <div class="fw-bold fs-5" style="color:#166534;">
                                    Rs. <fmt:formatNumber value="${financialSummary['totalCourseFees']}" pattern="#,##0.00"/>
                                </div>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <div class="card border-0 p-3 text-center" style="background:#eff6ff; border-radius:14px;">
                                <div class="text-muted small mb-1">Total Fees Collected</div>
                                <div class="fw-bold fs-5" style="color:#1d4ed8;">
                                    Rs. <fmt:formatNumber value="${financialSummary['feesCollected']}" pattern="#,##0.00"/>
                                </div>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <div class="card border-0 p-3 text-center" style="background:#fef2f2; border-radius:14px;">
                                <div class="text-muted small mb-1">Total Outstanding Fees</div>
                                <div class="fw-bold fs-5" style="color:#dc2626;">
                                    Rs. <fmt:formatNumber value="${financialSummary['totalOutstandingFee']}" pattern="#,##0.00"/>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Outstanding Fee Details -->
                <div class="col-12">
                    <div class="card border-0 shadow-sm">
                        <div class="card-header bg-white fw-bold border-0 pt-3">
                            &#128176; Outstanding Fee Details (Top 20)
                        </div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th>Student Name</th><th>Course</th><th>Batch</th>
                                        <th class="text-end">Outstanding (Rs.)</th>
                                        <th>Installments Paid</th><th>Payment Mode</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${outstandingFeeDetails}" var="row">
                                        <tr>
                                            <td class="fw-semibold">${row['full_name']}</td>
                                            <td>${row['course_name']}</td>
                                            <td>${row['batch_name']}</td>
                                            <td class="text-end text-danger fw-bold">
                                                <fmt:formatNumber value="${row['outstanding_fee']}" pattern="#,##0.00"/>
                                            </td>
                                            <td>${row['installments_paid']}</td>
                                            <td>${row['payment_mode'] != null ? row['payment_mode'] : '--'}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty outstandingFeeDetails}">
                                        <tr><td colspan="6" class="text-center text-muted py-3">&#10003; No outstanding fees!</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <!-- Fines & Discounts -->
                <div class="col-md-6">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">&#9888; Fine Details</div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light">
                                    <tr><th>Student</th><th>Course</th><th>Fine Details</th></tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${fineDetails}" var="row">
                                        <tr>
                                            <td class="fw-semibold">${row['full_name']}</td>
                                            <td>${row['course_name']}</td>
                                            <td>${row['fine_details']}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty fineDetails}">
                                        <tr><td colspan="3" class="text-center text-muted py-3">No fines recorded.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <div class="col-md-6">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">&#127991; Discount Details</div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light">
                                    <tr><th>Student</th><th>Course</th><th class="text-end">Discount (Rs.)</th></tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${discountDetails}" var="row">
                                        <tr>
                                            <td class="fw-semibold">${row['full_name']}</td>
                                            <td>${row['course_name']}</td>
                                            <td class="text-end text-warning fw-bold">
                                                <fmt:formatNumber value="${row['discount_given']}" pattern="#,##0.00"/>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty discountDetails}">
                                        <tr><td colspan="3" class="text-center text-muted py-3">No discounts recorded.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

            </div>
        </div>

        <!-- ===================== BATCH REPORTS ===================== -->
        <div class="tab-pane fade" id="tab-batch">
            <div class="row g-4">

                <!-- Batch Status Summary -->
                <div class="col-md-4">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">&#128197; Batches by Status</div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light"><tr><th>Status</th><th class="text-end">Count</th></tr></thead>
                                <tbody>
                                    <c:forEach items="${batchesByStatus}" var="e">
                                        <tr>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${e.key == 'ONGOING'}"><span class="badge-modern badge-success">${e.key}</span></c:when>
                                                    <c:when test="${e.key == 'UPCOMING'}"><span class="badge-modern badge-primary">${e.key}</span></c:when>
                                                    <c:otherwise><span class="badge-modern" style="background:#f3f4f6;color:#374151;">${e.key}</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end fw-semibold">${e.value}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty batchesByStatus}">
                                        <tr><td colspan="2" class="text-center text-muted py-3">No batches yet.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <!-- Students per Batch -->
                <div class="col-md-8">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">&#128101; Students per Batch</div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light">
                                    <tr><th>Batch</th><th>Course</th><th>Faculty</th><th>Timing</th><th>Status</th><th class="text-end">Students</th></tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${studentsPerBatch}" var="row">
                                        <tr>
                                            <td class="fw-semibold">${row['batch_name']}</td>
                                            <td>${row['course_name']}</td>
                                            <td>${row['faculty_name']}</td>
                                            <td><span class="text-muted small">${row['timing']}</span></td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${row['status'] == 'ONGOING'}"><span class="badge-modern badge-success">${row['status']}</span></c:when>
                                                    <c:when test="${row['status'] == 'UPCOMING'}"><span class="badge-modern badge-primary">${row['status']}</span></c:when>
                                                    <c:otherwise><span class="badge-modern" style="background:#f3f4f6;color:#374151;">${row['status']}</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end fw-bold">${row['total_students']}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty studentsPerBatch}">
                                        <tr><td colspan="6" class="text-center text-muted py-3">No batches found.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <!-- Starting Batches -->
                <div class="col-md-6">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">&#129395; Starting Batches (Next 30 Days)</div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light">
                                    <tr><th>Batch</th><th>Course</th><th>Faculty</th><th>Start Date</th><th>Timing</th></tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${startingBatches}" var="row">
                                        <tr>
                                            <td class="fw-semibold">${row['batch_name']}</td>
                                            <td>${row['course_name']}</td>
                                            <td>${row['faculty_name']}</td>
                                            <td>${row['start_date']}</td>
                                            <td>${row['timing']}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty startingBatches}">
                                        <tr><td colspan="5" class="text-center text-muted py-3">No batches starting in next 30 days.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <!-- Ending Batches -->
                <div class="col-md-6">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">&#127937; Ending Batches (Next 30 Days)</div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light">
                                    <tr><th>Batch</th><th>Course</th><th>Faculty</th><th>End Date</th><th>Timing</th></tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${endingBatches}" var="row">
                                        <tr>
                                            <td class="fw-semibold">${row['batch_name']}</td>
                                            <td>${row['course_name']}</td>
                                            <td>${row['faculty_name']}</td>
                                            <td>${row['end_date']}</td>
                                            <td>${row['timing']}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty endingBatches}">
                                        <tr><td colspan="5" class="text-center text-muted py-3">No batches ending in next 30 days.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

            </div>
        </div>

        <!-- ===================== EXAM REPORTS ===================== -->
        <div class="tab-pane fade" id="tab-exam">
            <div class="row g-4">

                <!-- Pass/Fail Summary -->
                <div class="col-md-4">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">&#128203; Exam Results Summary</div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light"><tr><th>Result</th><th class="text-end">Count</th></tr></thead>
                                <tbody>
                                    <c:forEach items="${examResultsByStatus}" var="e">
                                        <tr>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${e.key == 'PASS'}"><span class="badge-modern badge-success">${e.key}</span></c:when>
                                                    <c:otherwise><span class="badge-modern badge-danger">${e.key}</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end fw-semibold">${e.value}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty examResultsByStatus}">
                                        <tr><td colspan="2" class="text-center text-muted py-3">No exam results yet.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <!-- Detailed Exam Report -->
                <div class="col-md-8">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">&#128221; Exam-wise Results (Batch Report)</div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th>Exam</th><th>Batch</th><th>Course</th><th>Date</th>
                                        <th class="text-end">Total Marks</th>
                                        <th class="text-end">Appeared</th>
                                        <th class="text-end text-success">Passed</th>
                                        <th class="text-end text-danger">Failed</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${examResultDetails}" var="row">
                                        <tr>
                                            <td class="fw-semibold">${row['exam_name']}</td>
                                            <td>${row['batch_name']}</td>
                                            <td>${row['course_name']}</td>
                                            <td>${row['exam_date']}</td>
                                            <td class="text-end">${row['total_marks']}</td>
                                            <td class="text-end">${row['total_appeared']}</td>
                                            <td class="text-end text-success fw-bold">${row['passed']}</td>
                                            <td class="text-end text-danger fw-bold">${row['failed']}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty examResultDetails}">
                                        <tr><td colspan="8" class="text-center text-muted py-3">No exam data available.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

            </div>
        </div>

        <!-- ===================== ENQUIRY REPORTS ===================== -->
        <div class="tab-pane fade" id="tab-enquiry">
            <div class="row g-4">
                <div class="col-md-6">
                    <div class="card border-0 shadow-sm h-100">
                        <div class="card-header bg-white fw-bold border-0 pt-3">&#128172; Enquiries by Status</div>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0">
                                <thead class="table-light"><tr><th>Status</th><th class="text-end">Count</th></tr></thead>
                                <tbody>
                                    <c:forEach items="${enquiriesByStatus}" var="e">
                                        <tr>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${e.key == 'NEW'}"><span class="badge-modern badge-primary">${e.key}</span></c:when>
                                                    <c:when test="${e.key == 'IN_PROGRESS'}"><span class="badge-modern" style="background:#fef9c3;color:#854d0e;">${e.key}</span></c:when>
                                                    <c:when test="${e.key == 'CONVERTED'}"><span class="badge-modern badge-success">${e.key}</span></c:when>
                                                    <c:otherwise><span class="badge-modern badge-danger">${e.key}</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end fw-semibold">${e.value}</td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty enquiriesByStatus}">
                                        <tr><td colspan="2" class="text-center text-muted py-3">No enquiries yet.</td></tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
                <div class="col-md-6 d-flex align-items-center justify-content-center">
                    <div class="text-center">
                        <a href="${pageContext.request.contextPath}/enquiries" class="btn btn-primary btn-lg">
                            <i class="bi bi-chat-left-dots me-2"></i> Manage Enquiries
                        </a>
                        <p class="text-muted mt-2 small">Go to the Enquiries module to add, edit, and follow up on leads.</p>
                    </div>
                </div>
            </div>
        </div>

    </div><!-- end tab-content -->

</div><!-- end zeal-content -->

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
