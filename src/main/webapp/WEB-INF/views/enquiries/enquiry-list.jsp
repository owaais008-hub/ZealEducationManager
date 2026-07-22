<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h4 class="mb-0">Enquiry Management</h4>
            <small class="text-muted">${totalRecords} total enquir${totalRecords == 1 ? 'y' : 'ies'}</small>
        </div>
        <a href="${pageContext.request.contextPath}/enquiries?action=new" class="btn btn-primary">
            + Add Enquiry
        </a>
    </div>

    <div class="card mb-3">
        <div class="card-body py-2">
            <form action="${pageContext.request.contextPath}/enquiries" method="get" class="row g-2 align-items-center">
                <div class="col-auto flex-grow-1">
                    <input type="text" name="search" class="form-control" placeholder="Search by name, email or phone"
                           value="${not empty searchKeyword ? searchKeyword : ''}">
                </div>
                <div class="col-auto">
                    <button type="submit" class="btn btn-outline-primary">Search</button>
                </div>
                <c:if test="${not empty searchKeyword}">
                    <div class="col-auto">
                        <a href="${pageContext.request.contextPath}/enquiries" class="btn btn-outline-secondary">Clear</a>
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
                        <th>Name</th>
                        <th>Email</th>
                        <th>Phone</th>
                        <th>Course Interested</th>
                        <th>Follow-up</th>
                        <th>Status</th>
                        <th class="text-end">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty enquiries}">
                            <tr>
                                <td colspan="8" class="text-center text-muted py-4">No enquiries found.</td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach items="${enquiries}" var="enquiry">
                                <tr>
                                    <td>${enquiry.enquiryId}</td>
                                    <td>${enquiry.fullName}</td>
                                    <td>${enquiry.email}</td>
                                    <td>${enquiry.phone}</td>
                                    <td>${not empty enquiry.courseName ? enquiry.courseName : '<span class="text-muted">-</span>'}</td>
                                    <td>${not empty enquiry.followUpDate ? enquiry.followUpDate : '<span class="text-muted">-</span>'}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${enquiry.status == 'NEW'}">
                                                <span class="badge bg-info text-dark">New</span>
                                            </c:when>
                                            <c:when test="${enquiry.status == 'IN_PROGRESS'}">
                                                <span class="badge bg-warning text-dark">In Progress</span>
                                            </c:when>
                                            <c:when test="${enquiry.status == 'CONVERTED'}">
                                                <span class="badge bg-success">Converted</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-secondary">Closed</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-end table-actions">
                                        <a href="${pageContext.request.contextPath}/enquiries?action=edit&id=${enquiry.enquiryId}"
                                           class="btn btn-sm btn-outline-primary">Edit</a>
                                        <form action="${pageContext.request.contextPath}/enquiries" method="post"
                                              class="d-inline" onsubmit="return confirmDelete('${enquiry.fullName}')">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${enquiry.enquiryId}">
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
                    <c:url var="pageUrl" value="/enquiries">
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
