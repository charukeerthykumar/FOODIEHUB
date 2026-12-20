<% request.setAttribute("pageTitle", "Order Tracking | FoodieHub"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="container py-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <a href="${pageContext.request.contextPath}/orders" class="fh-btn fh-btn-outline fh-btn-sm">
            &larr; Back to Orders
        </a>
        <span class="fh-badge fh-badge-info"><i class="bi bi-database-check"></i> Order-Status Tracking</span>
    </div>

    <c:if test="${isNewOrder}">
        <div class="fh-card p-4 mb-4 border-0" style="background: var(--fh-green-soft);">
            <div class="d-flex align-items-center gap-3">
                <i class="bi bi-check-circle-fill text-success fs-1"></i>
                <div>
                    <h4 class="fw-bold mb-1">Order Confirmed!</h4>
                    <p class="mb-0 text-muted">Order <strong><c:out value="${order.orderNumber}"/></strong> has been received by our kitchen and queued for preparation.</p>
                </div>
            </div>
        </div>
    </c:if>

    <div class="fh-card p-4 p-md-5 mb-4">
        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
            <div>
                <h2 class="fw-bold mb-0">Order <c:out value="${order.orderNumber}"/></h2>
                <small class="text-muted">Placed on <fmt:formatDate value="${order.createdAt}" pattern="dd MMM yyyy, hh:mm a"/></small>
            </div>
            <div class="d-flex flex-wrap gap-2 align-items-center">
                <span class="fh-badge fh-badge-info"><c:out value="${order.paymentMethod}"/> &bull; <c:out value="${order.paymentStatus}"/></span>
                <span class="fh-badge ${order.orderStatus == 'DELIVERED' ? 'fh-badge-success' : (order.orderStatus == 'CANCELLED' ? 'fh-badge-danger' : 'fh-badge-primary')}">
                    <c:out value="${order.orderStatus}"/>
                </span>
            </div>
        </div>

        <c:choose>
            <c:when test="${order.orderStatus == 'CANCELLED'}">
                <div class="alert alert-danger rounded-4 mb-0">
                    <strong>This order was cancelled.</strong>
                    <c:if test="${not empty order.cancellationReason}">
                        Reason: <c:out value="${order.cancellationReason}"/>
                    </c:if>
                </div>
            </c:when>
            <c:otherwise>
                <div class="fh-stepper my-4">
                    <c:set var="step" value="${order.progressStep}"/>
                    <div class="fh-step ${step > 1 ? 'done' : (step == 1 ? 'current' : '')}">
                        <div class="fh-step-circle"><i class="bi bi-receipt"></i></div>
                        <div class="fw-bold small">PLACED</div>
                    </div>
                    <div class="fh-step ${step > 2 ? 'done' : (step == 2 ? 'current' : '')}">
                        <div class="fh-step-circle"><i class="bi bi-check2-circle"></i></div>
                        <div class="fw-bold small">ACCEPTED</div>
                    </div>
                    <div class="fh-step ${step > 3 ? 'done' : (step == 3 ? 'current' : '')}">
                        <div class="fh-step-circle"><i class="bi bi-fire"></i></div>
                        <div class="fw-bold small">PREPARING</div>
                    </div>
                    <div class="fh-step ${step > 4 ? 'done' : (step == 4 ? 'current' : '')}">
                        <div class="fh-step-circle"><i class="bi bi-bag-check"></i></div>
                        <div class="fw-bold small">OUT FOR DELIVERY</div>
                    </div>
                    <div class="fh-step ${step == 5 ? 'done' : ''}">
                        <div class="fh-step-circle"><i class="bi bi-house-check"></i></div>
                        <div class="fw-bold small">DELIVERED</div>
                    </div>
                </div>
                <p class="small text-muted text-center mb-0">
                    Displays live kitchen &amp; delivery status updates synced from the FoodieHub restaurant portal (not GPS courier tracking).
                </p>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="row g-4">
        <div class="col-lg-7">
            <div class="fh-card p-4">
                <h5 class="fw-bold mb-3">Ordered Items</h5>
                <div class="table-responsive">
                    <table class="table align-middle mb-0">
                        <thead class="table-light">
                        <tr>
                            <th>Dish</th>
                            <th class="text-center">Qty</th>
                            <th class="text-end">Price</th>
                            <th class="text-end">Total</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="oi" items="${order.items}">
                            <tr>
                                <td>
                                    <span class="fh-diet-dot ${oi.vegSnapshot ? '' : 'nonveg'} me-2"></span>
                                    <span class="fw-semibold"><c:out value="${oi.foodNameSnapshot}"/></span>
                                </td>
                                <td class="text-center">${oi.quantity}</td>
                                <td class="text-end">Rs. <fmt:formatNumber value="${oi.unitPrice}" minFractionDigits="2"/></td>
                                <td class="text-end fw-bold">Rs. <fmt:formatNumber value="${oi.lineTotal}" minFractionDigits="2"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <div class="col-lg-5 d-grid gap-3 align-content-start">
            <div class="fh-card p-4">
                <h5 class="fw-bold mb-3">Delivery &amp; Bill Details</h5>
                <div class="small mb-2"><strong>Recipient:</strong> <c:out value="${order.deliveryRecipient}"/> (<c:out value="${order.deliveryPhone}"/>)</div>
                <div class="small text-muted mb-3"><strong>Address:</strong> <c:out value="${order.deliveryAddressSnapshot}"/></div>
                <c:if test="${not empty order.specialInstructions}">
                    <div class="small text-muted mb-3"><strong>Notes:</strong> <c:out value="${order.specialInstructions}"/></div>
                </c:if>
                <hr style="border-color: var(--fh-border);">
                <div class="d-flex justify-content-between small mb-1"><span>Subtotal</span><span>Rs. <fmt:formatNumber value="${order.subtotal}" minFractionDigits="2"/></span></div>
                <c:if test="${order.discountAmount > 0}">
                    <div class="d-flex justify-content-between small text-success mb-1"><span>Discount</span><span>- Rs. <fmt:formatNumber value="${order.discountAmount}" minFractionDigits="2"/></span></div>
                </c:if>
                <div class="d-flex justify-content-between small mb-1"><span>Delivery Fee</span><span>Rs. <fmt:formatNumber value="${order.deliveryFee}" minFractionDigits="2"/></span></div>
                <div class="d-flex justify-content-between small mb-2"><span>GST</span><span>Rs. <fmt:formatNumber value="${order.taxAmount}" minFractionDigits="2"/></span></div>
                <div class="d-flex justify-content-between fs-5 fw-bold pt-2 border-top" style="border-color: var(--fh-border) !important;">
                    <span>Total</span>
                    <span class="text-primary">Rs. <fmt:formatNumber value="${order.totalAmount}" minFractionDigits="2"/></span>
                </div>
            </div>

            <c:if test="${order.cancellableByCustomer}">
                <div class="fh-card p-4 border-danger">
                    <h6 class="fw-bold text-danger mb-2">Need to cancel this order?</h6>
                    <p class="small text-muted mb-3">Orders can be cancelled before kitchen preparation begins.</p>
                    <form action="${pageContext.request.contextPath}/orders" method="post">
                        <input type="hidden" name="action" value="cancel">
                        <input type="hidden" name="orderNumber" value="<c:out value='${order.orderNumber}'/>">
                        <input type="text" name="reason" class="form-control form-control-sm mb-2" placeholder="Optional cancellation reason">
                        <button type="submit" class="btn btn-sm btn-outline-danger w-100 rounded-3"
                                onclick="return confirm('Cancel this order?');">Cancel Order</button>
                    </form>
                </div>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
