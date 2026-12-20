<% request.setAttribute("adminTitle", "Manage Reviews"); request.setAttribute("activeAdminNav", "reviews"); %>
<%@ include file="/WEB-INF/views/common/admin-sidebar.jspf" %>

<h2 class="fw-bold mb-4">Customer Reviews Moderation</h2>

<div class="fh-card p-4">
    <div class="table-responsive">
        <table class="table align-middle mb-0">
            <thead class="table-light">
            <tr>
                <th>Dish</th>
                <th>Customer</th>
                <th>Rating</th>
                <th>Comment</th>
                <th>Date</th>
                <th class="text-end">Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="rev" items="${reviews}">
                <tr>
                    <td class="fw-bold"><c:out value="${rev.foodItemName}"/></td>
                    <td><c:out value="${rev.customerName}"/></td>
                    <td class="text-warning">${rev.rating} &#9733;</td>
                    <td class="small"><c:out value="${rev.comment}"/></td>
                    <td class="small text-muted"><fmt:formatDate value="${rev.createdAt}" pattern="dd MMM yyyy"/></td>
                    <td class="text-end">
                        <form action="${pageContext.request.contextPath}/admin/reviews" method="post">
                            <input type="hidden" name="id" value="${rev.id}">
                            <button type="submit" class="btn btn-sm btn-outline-danger rounded-3" onclick="return confirm('Delete this review?');">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
