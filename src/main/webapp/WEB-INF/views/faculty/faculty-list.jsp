<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp" />
<jsp:include page="/WEB-INF/views/common/sidebar.jsp" />

<div class="zeal-content">

    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h4 class="mb-0">Faculty Management</h4>
            <small class="text-muted">${totalRecords} total faculty member${totalRecords == 1 ? '' : 's'}</small>
        </div>
        <a href="${pageContext.request.contextPath}/faculty?action=new" class="btn btn-primary">
            + Add Faculty
        </a>
    </div>

    <div class="card mb-3">
        <div class="card-body py-2">
            <form action="${pageContext.request.contextPath}/faculty" method="get" class="row g-2 align-items-center">
                <div class="col-auto flex-grow-1">
                    <input type="text" name="search" class="form-control" placeholder="Search by name, email or phone"
                           value="${not empty searchKeyword ? searchKeyword : ''}">
                </div>
                <div class="col-auto">
                    <button type="submit" class="btn btn-outline-primary">Search</button>
                </div>
                <c:if test="${not empty searchKeyword}">
                    <div class="col-auto">
                        <a href="${pageContext.request.contextPath}/faculty" class="btn btn-outline-secondary">Clear</a>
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
                        <th>Qualification</th>
                        <th>Specialization</th>
                        <th>Joined</th>
                        <th>Status</th>
                        <th class="text-end">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty facultyList}">
                            <tr>
                                <td colspan="9" class="text-center text-muted py-4">No faculty members found.</td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach items="${facultyList}" var="faculty">
                                <tr>
                                    <td>${faculty.facultyId}</td>
                                    <td>${faculty.fullName}</td>
                                    <td>${faculty.email}</td>
                                    <td>${faculty.phone}</td>
                                    <td>${faculty.qualification}</td>
                                    <td>${faculty.specialization}</td>
                                    <td>${faculty.joiningDate}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${faculty.status == 'ACTIVE'}">
                                                <span class="badge bg-success">Active</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-secondary">Inactive</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-end table-actions">
                                        <a href="${pageContext.request.contextPath}/faculty?action=edit&id=${faculty.facultyId}"
                                           class="btn btn-sm btn-outline-primary">Edit</a>
                                        <form action="${pageContext.request.contextPath}/faculty" method="post"
                                              class="d-inline" onsubmit="return confirmDelete('${faculty.fullName}')">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${faculty.facultyId}">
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
                    <c:url var="pageUrl" value="/faculty">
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
