<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h4 class="mb-0">Exam Management</h4>
            <small class="text-muted">${totalRecords} total exam${totalRecords == 1 ? '' : 's'}</small>
        </div>
        <a href="${pageContext.request.contextPath}/exams?action=new" class="btn btn-primary">
            + Schedule Exam
        </a>
    </div>

    <div class="card mb-3">
        <div class="card-body py-2">
            <form action="${pageContext.request.contextPath}/exams" method="get" class="row g-2 align-items-center">
                <div class="col-auto flex-grow-1">
                    <input type="text" name="search" class="form-control" placeholder="Search by exam name"
                           value="${not empty searchKeyword ? searchKeyword : ''}">
                </div>
                <div class="col-auto">
                    <button type="submit" class="btn btn-outline-primary">Search</button>
                </div>
                <c:if test="${not empty searchKeyword}">
                    <div class="col-auto">
                        <a href="${pageContext.request.contextPath}/exams" class="btn btn-outline-secondary">Clear</a>
                    </div>
                </c:if>
            </form>
        </div>
    </div>

    <div class="card">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>#</th>
                        <th>Exam Name</th>
                        <th>Batch</th>
                        <th>Date</th>
                        <th>Total Marks</th>
                        <th>Passing Marks</th>
                        <th>Status</th>
                        <th class="text-end">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty exams}">
                            <tr>
                                <td colspan="8" class="text-center text-muted py-4">No exams found.</td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach items="${exams}" var="exam">
                                <tr>
                                    <td>${exam.examId}</td>
                                    <td>${exam.examName}</td>
                                    <td>${exam.batchName}</td>
                                    <td>${exam.examDate}</td>
                                    <td>${exam.totalMarks}</td>
                                    <td>${exam.passingMarks}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${exam.status == 'SCHEDULED'}">
                                                <span class="badge bg-info text-dark">Scheduled</span>
                                            </c:when>
                                            <c:when test="${exam.status == 'COMPLETED'}">
                                                <span class="badge bg-success">Completed</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-danger">Cancelled</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-end table-actions">
                                        <a href="${pageContext.request.contextPath}/exam-results?examId=${exam.examId}"
                                           class="btn btn-sm btn-outline-success">Results</a>
                                        <a href="${pageContext.request.contextPath}/exams?action=edit&id=${exam.examId}"
                                           class="btn btn-sm btn-outline-primary">Edit</a>
                                        <form action="${pageContext.request.contextPath}/exams" method="post"
                                              class="d-inline" onsubmit="return confirmDelete('${exam.examName}')">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${exam.examId}">
                                            <button type="submit" class="btn btn-sm btn-outline-danger">Delete</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>

    <c:if test="${totalPages > 1}">
        <nav class="mt-3">
            <ul class="pagination justify-content-center">
                <c:forEach begin="1" end="${totalPages}" var="p">
                    <c:url var="pageUrl" value="/exams">
                        <c:param name="page" value="${p}" />
                        <c:if test="${not empty searchKeyword}">
                            <c:param name="search" value="${searchKeyword}" />
                        </c:if>
                    </c:url>
                    <li class="page-item ${p == currentPage ? 'active' : ''}">
                        <a class="page-link" href="${pageUrl}">${p}</a>
                    </li>
                </c:forEach>
            </ul>
        </nav>
    </c:if>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
