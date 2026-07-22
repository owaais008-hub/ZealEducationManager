<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h4 class="mb-0">Candidate Management</h4>
            <small class="text-muted">${totalRecords} total candidate${totalRecords == 1 ? '' : 's'}</small>
        </div>
        <a href="${pageContext.request.contextPath}/candidates?action=new" class="btn btn-primary">
            + Add Candidate
        </a>
    </div>

    <div class="card mb-3">
        <div class="card-body py-2">
            <form action="${pageContext.request.contextPath}/candidates" method="get" class="row g-2 align-items-center">
                <div class="col-auto flex-grow-1">
                    <input type="text" name="search" class="form-control" placeholder="Search by name, email or phone"
                           value="${not empty searchKeyword ? searchKeyword : ''}">
                </div>
                <div class="col-auto">
                    <button type="submit" class="btn btn-outline-primary">Search</button>
                </div>
                <c:if test="${not empty searchKeyword}">
                    <div class="col-auto">
                        <a href="${pageContext.request.contextPath}/candidates" class="btn btn-outline-secondary">Clear</a>
                    </div>
                </c:if>
            </form>
        </div>
    </div>

    <div class="table-responsive animate-fade-in-up delay-1">
        <table class="table table-modern align-middle w-100">
            <thead>
                <tr>
                        <th>#</th>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Phone</th>
                        <th>Course</th>
                        <th>Batch</th>
                        <th>Status</th>
                        <th class="text-end">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty candidates}">
                            <tr>
                                <td colspan="8" class="text-center text-muted py-4">
                                    No candidates found.
                                </td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach items="${candidates}" var="candidate">
                                <tr>
                                    <td>${candidate.candidateId}</td>
                                    <td>${candidate.fullName}</td>
                                    <td>${candidate.email}</td>
                                    <td>${candidate.phone}</td>
                                    <td>${candidate.courseName}</td>
                                    <td>${not empty candidate.batchName ? candidate.batchName : '<span class="text-muted">Unassigned</span>'}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${candidate.status == 'ACTIVE'}">
                                                <span class="badge-modern badge-success">Active</span>
                                            </c:when>
                                            <c:when test="${candidate.status == 'COMPLETED'}">
                                                <span class="badge-modern badge-primary">Completed</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge-modern badge-danger">Dropped</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-end table-actions">
                                        <a href="${pageContext.request.contextPath}/candidates?action=edit&id=${candidate.candidateId}"
                                           class="btn btn-sm btn-outline-primary">Edit</a>
                                        <form action="${pageContext.request.contextPath}/candidates" method="post"
                                              class="d-inline" onsubmit="return confirmDelete('${candidate.fullName}')">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${candidate.candidateId}">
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

    <c:if test="${totalPages > 1}">
        <nav class="mt-3">
            <ul class="pagination justify-content-center">
                <c:forEach begin="1" end="${totalPages}" var="p">
                    <c:url var="pageUrl" value="/candidates">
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
