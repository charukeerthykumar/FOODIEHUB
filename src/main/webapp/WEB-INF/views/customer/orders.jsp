<% request.setAttribute("pageTitle", "My Orders | FoodieHub"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="container py-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
            <span class="fh-badge fh-badge-primary mb-1">Order History</span>
            <h1 class="fw-bold mb-0">My Orders</h1>
        </div>
        <a href="${pageContext.request.contextPath}/menu" class="fh-btn fh-btn-primary fh-btn-sm">
            <i class="bi bi-plus-lg"></i> Order Food
        </a>
    </div>

    <c:choose>
        <c:when test="${empty orders}">
            <div class="fh-card p-5 text-center mx-auto my-4" style="max-width: 560px;">
                <div class="fh-benefit-icon mx-auto mb-3" style="width:72px;height:72px;font-size:2rem;border-radius:22px;">
                    <i class="bi bi-receipt"></i>
                </div>
                <h4 class="fw-bold mb-2">No orders placed yet</h4>
                <p class="text-muted mb-4">Once you place an order, you can track its preparation and reorder anytime.</p>
                <a href="${pageContext.request.contextPath}/menu" class="fh-btn fh-btn-primary px-4 py-3">Browse Menu</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="d-grid gap-3">
                <c:forEach var="ord" items="${orders}">
                    <div class="fh-card p-4">
                        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 pb-3 border-bottom" style="border-color: var(--fh-border) !important;">
                            <div>
                                <span class="fw-bold fs-5"><c:out value="${ord.orderNumber}"/></span>
                                <span class="text-muted small ms-2">
                                    <i class="bi bi-calendar3 me-1"></i>
                                    <fmt:formatDate value="${ord.createdAt}" pattern="dd MMM yyyy, hh:mm a"/>
                                </span>
                            </div>
                            <div class="d-flex align-items-center gap-2">
                                <span class="fh-badge ${ord.orderStatus == 'DELIVERED' ? 'fh-badge-success' : (ord.orderStatus == 'CANCELLED' ? 'fh-badge-danger' : 'fh-badge-primary')}">
                                    <c:out value="${ord.orderStatus}"/>
                                </span>
                                <span class="fw-bold fs-5 ms-2 text-dark">Rs. <fmt:formatNumber value="${ord.totalAmount}" minFractionDigits="2"/></span>
                            </div>
                        </div>

                        <div class="row align-items-center pt-3 g-3">
                            <div class="col-md-7">
                                <div class="fw-semibold small mb-1">
                                    <c:forEach var="oi" items="${ord.items}" varStatus="st">
                                        ${oi.quantity} &times; <c:out value="${oi.foodNameSnapshot}"/><c:if test="${!st.last}">, </c:if>
                                    </c:forEach>
                                </div>
                                <div class="small text-muted">
                                    <i class="bi bi-geo-alt-fill text-primary me-1"></i><c:out value="${ord.deliveryAddressSnapshot}"/>
                                </div>
                            </div>
                            <div class="col-md-5 d-flex flex-wrap justify-content-md-end gap-2">
                                <a href="${pageContext.request.contextPath}/order-track?orderNumber=${ord.orderNumber}"
                                   class="fh-btn fh-btn-dark fh-btn-sm">
                                    <i class="bi bi-clock-history"></i> Track Status
                                </a>
                                <form action="${pageContext.request.contextPath}/orders" method="post">
                                    <input type="hidden" name="action" value="reorder">
                                    <input type="hidden" name="orderNumber" value="<c:out value='${ord.orderNumber}'/>">
                                    <button type="submit" class="fh-btn fh-btn-outline fh-btn-sm">
                                        <i class="bi bi-arrow-repeat"></i> Reorder
                                    </button>
                                </form>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
