<% request.setAttribute("adminTitle", "Order Management"); request.setAttribute("activeAdminNav", "orders"); %>
<%@ include file="/WEB-INF/views/common/admin-sidebar.jspf" %>

<div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
    <h2 class="fw-bold mb-0">Order Management</h2>
    <div class="d-flex flex-wrap gap-1">
        <a href="${pageContext.request.contextPath}/admin/orders?status=ALL"
           class="fh-btn fh-btn-sm rounded-pill ${statusFilter == 'ALL' ? 'fh-btn-dark' : 'fh-btn-outline'}">All</a>
        <c:forEach var="st" items="${validStatuses}">
            <a href="${pageContext.request.contextPath}/admin/orders?status=${st}"
               class="fh-btn fh-btn-sm rounded-pill ${statusFilter == st ? 'fh-btn-primary' : 'fh-btn-outline'}">
                <c:out value="${st}"/>
            </a>
        </c:forEach>
    </div>
</div>

<!-- Order Detail Inspection Card -->
<c:if test="${detailOrder != null}">
    <div class="fh-card p-4 mb-4 border-primary">
        <div class="d-flex justify-content-between align-items-start mb-3">
            <div>
                <span class="fh-badge fh-badge-primary">INSPECTING ORDER</span>
                <h4 class="fw-bold mt-1 mb-0"><c:out value="${detailOrder.orderNumber}"/></h4>
                <small class="text-muted">Customer: <c:out value="${detailOrder.customerName}"/> (<c:out value="${detailOrder.customerEmail}"/>)</small>
            </div>
            <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-sm btn-outline-secondary rounded-3">Close</a>
        </div>

        <div class="row g-3">
            <div class="col-md-6">
                <h6>Items Ordered</h6>
                <ul class="list-group list-group-flush small">
                    <c:forEach var="oi" items="${detailOrder.items}">
                        <li class="list-group-item d-flex justify-content-between px-0">
                            <span>${oi.quantity} &times; <c:out value="${oi.foodNameSnapshot}"/></span>
                            <strong>Rs. <fmt:formatNumber value="${oi.lineTotal}" minFractionDigits="2"/></strong>
                        </li>
                    </c:forEach>
                </ul>
                <div class="fw-bold mt-2">Total: Rs. <fmt:formatNumber value="${detailOrder.totalAmount}" minFractionDigits="2"/></div>
            </div>
            <div class="col-md-6">
                <h6>Delivery Information</h6>
                <p class="small mb-1"><strong>Recipient:</strong> <c:out value="${detailOrder.deliveryRecipient}"/> (<c:out value="${detailOrder.deliveryPhone}"/>)</p>
                <p class="small text-muted mb-2"><c:out value="${detailOrder.deliveryAddressSnapshot}"/></p>
                <c:if test="${not empty detailOrder.specialInstructions}">
                    <p class="small text-info mb-3"><strong>Notes:</strong> <c:out value="${detailOrder.specialInstructions}"/></p>
                </c:if>

                <form action="${pageContext.request.contextPath}/admin/orders" method="post" class="d-flex flex-wrap gap-2">
                    <input type="hidden" name="orderId" value="${detailOrder.id}">
                    <input type="hidden" name="detail" value="1">
                    <select name="orderStatus" class="form-select form-select-sm" style="width:auto;">
                        <c:forEach var="st" items="${validStatuses}">
                            <option value="${st}" ${detailOrder.orderStatus == st ? 'selected' : ''}>${st}</option>
                        </c:forEach>
                    </select>
                    <input type="text" name="cancellationReason" class="form-control form-control-sm" style="max-width:210px;"
                           placeholder="Cancel reason (if cancelling)">
                    <button type="submit" class="fh-btn fh-btn-primary fh-btn-sm">Update Status</button>
                </form>
            </div>
        </div>
    </div>
</c:if>

<div class="fh-card p-4">
    <div class="table-responsive">
        <table class="table align-middle mb-0">
            <thead class="table-light">
            <tr>
                <th>Order #</th>
                <th>Customer</th>
                <th>Items</th>
                <th>Payment</th>
                <th>Total</th>
                <th>Status</th>
                <th>Quick Update</th>
                <th class="text-end">Details</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="ord" items="${orders}">
                <tr>
                    <td class="fw-bold"><c:out value="${ord.orderNumber}"/></td>
                    <td>
                        <div class="fw-semibold small"><c:out value="${ord.customerName}"/></div>
                        <small class="text-muted"><fmt:formatDate value="${ord.createdAt}" pattern="dd MMM, hh:mm a"/></small>
                    </td>
                    <td class="small">${ord.items.size()} item(s)</td>
                    <td class="small">
                        <span class="fh-badge fh-badge-info">${ord.paymentMethod}</span>
                    </td>
                    <td class="fw-bold">Rs. <fmt:formatNumber value="${ord.totalAmount}" minFractionDigits="2"/></td>
                    <td>
                        <span class="fh-badge ${ord.orderStatus == 'DELIVERED' ? 'fh-badge-success' : (ord.orderStatus == 'CANCELLED' ? 'fh-badge-danger' : 'fh-badge-primary')}">
                            <c:out value="${ord.orderStatus}"/>
                        </span>
                    </td>
                    <td>
                        <form action="${pageContext.request.contextPath}/admin/orders" method="post" class="d-flex gap-1">
                            <input type="hidden" name="orderId" value="${ord.id}">
                            <select name="orderStatus" class="form-select form-select-sm" style="width: 155px;">
                                <c:forEach var="st" items="${validStatuses}">
                                    <option value="${st}" ${ord.orderStatus == st ? 'selected' : ''}>${st}</option>
                                </c:forEach>
                            </select>
                            <button type="submit" class="btn btn-sm btn-dark rounded-3">Save</button>
                        </form>
                    </td>
                    <td class="text-end">
                        <a href="${pageContext.request.contextPath}/admin/orders?id=${ord.id}" class="btn btn-sm btn-outline-primary rounded-3">View</a>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
