<% request.setAttribute("adminTitle", "Manage Customers"); request.setAttribute("activeAdminNav", "customers"); %>
<%@ include file="/WEB-INF/views/common/admin-sidebar.jspf" %>

<h2 class="fw-bold mb-4">Customer Management</h2>

<div class="fh-card p-4">
    <div class="table-responsive">
        <table class="table align-middle mb-0">
            <thead class="table-light">
            <tr>
                <th>Customer</th>
                <th>Phone</th>
                <th>Total Orders</th>
                <th>Total Spent</th>
                <th>Joined</th>
                <th>Status</th>
                <th class="text-end">Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="cust" items="${customers}">
                <tr>
                    <td>
                        <div class="fw-bold"><c:out value="${cust.fullName}"/></div>
                        <small class="text-muted"><c:out value="${cust.email}"/></small>
                    </td>
                    <td><c:out value="${cust.phone}"/></td>
                    <td>${cust.totalOrders}</td>
                    <td class="fw-bold">Rs. <fmt:formatNumber value="${cust.totalSpent}" minFractionDigits="2"/></td>
                    <td class="small text-muted"><fmt:formatDate value="${cust.createdAt}" pattern="dd MMM yyyy"/></td>
                    <td>
                        <span class="fh-badge ${cust.active ? 'fh-badge-success' : 'fh-badge-danger'}">
                            ${cust.active ? 'Active' : 'Suspended'}
                        </span>
                    </td>
                    <td class="text-end">
                        <form action="${pageContext.request.contextPath}/admin/customers" method="post">
                            <input type="hidden" name="id" value="${cust.id}">
                            <input type="hidden" name="active" value="${!cust.active}">
                            <button type="submit" class="btn btn-sm rounded-3 ${cust.active ? 'btn-outline-danger' : 'btn-outline-success'}">
                                ${cust.active ? 'Suspend' : 'Activate'}
                            </button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
