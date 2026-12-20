<% request.setAttribute("pageTitle", "Shopping Cart | FoodieHub"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="container py-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
        <div>
            <span class="fh-badge fh-badge-primary mb-1">Your Order Bag</span>
            <h1 class="fw-bold mb-0">Shopping Cart</h1>
        </div>
        <a href="${pageContext.request.contextPath}/menu" class="fh-btn fh-btn-outline fh-btn-sm">
            <i class="bi bi-arrow-left"></i> Continue Shopping
        </a>
    </div>

    <c:choose>
        <c:when test="${empty cartItems}">
            <div class="fh-card p-5 text-center my-4 mx-auto" style="max-width: 580px;">
                <div class="fh-benefit-icon mx-auto mb-3" style="width:72px;height:72px;font-size:2rem;border-radius:22px;">
                    <i class="bi bi-bag-heart"></i>
                </div>
                <h3 class="fw-bold mb-2">Your cart is feeling hungry</h3>
                <p class="text-muted mb-4">
                    Explore wood-fired sourdough pizzas, fragrant biryanis, gourmet burgers, and molten desserts made fresh to order.
                </p>
                <a href="${pageContext.request.contextPath}/menu" class="fh-btn fh-btn-primary px-4 py-3">
                    <i class="bi bi-grid-fill"></i> Explore Menu
                </a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-4">
                <div class="col-lg-8">
                    <div class="fh-card p-3 p-md-4">
                        <div class="d-flex justify-content-between align-items-center pb-3 mb-3 border-bottom" style="border-color: var(--fh-border) !important;">
                            <span class="fw-bold">${cartItems.size()} Dish(es) in Cart</span>
                            <form action="${pageContext.request.contextPath}/cart" method="post">
                                <input type="hidden" name="action" value="clear">
                                <button type="submit" class="btn btn-sm btn-link text-danger text-decoration-none fw-semibold p-0">
                                    <i class="bi bi-trash3 me-1"></i>Clear Cart
                                </button>
                            </form>
                        </div>

                        <div class="d-grid gap-3">
                            <c:forEach var="item" items="${cartItems}">
                                <c:choose>
                                    <c:when test="${item.imageUrl.startsWith('assets/uploads/') || item.imageUrl.startsWith('assets/images/foods/')}">
                                        <c:set var="cartImg" value="${item.imageUrl}"/>
                                    </c:when>
                                    <c:otherwise>
                                        <c:set var="cartImg" value="assets/images/foods/${item.foodSlug}.jpg"/>
                                    </c:otherwise>
                                </c:choose>
                                <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 pb-3 border-bottom" style="border-color: var(--fh-border) !important;">
                                    <div class="d-flex align-items-center gap-3">
                                        <a href="${pageContext.request.contextPath}/food?id=${item.foodItemId}">
                                            <img src="${pageContext.request.contextPath}/${cartImg}"
                                                 onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/${item.imageUrl}';"
                                                 alt="<c:out value='${item.foodName}'/>"
                                                 style="width:86px;height:72px;object-fit:cover;border-radius:14px;border:1px solid var(--fh-border);">
                                        </a>
                                        <div>
                                            <div class="d-flex align-items-center gap-2 mb-1">
                                                <span class="fh-diet-dot ${item.veg ? '' : 'nonveg'}"></span>
                                                <a href="${pageContext.request.contextPath}/food?id=${item.foodItemId}" class="fw-bold text-dark fs-6">
                                                    <c:out value="${item.foodName}"/>
                                                </a>
                                            </div>
                                            <div class="small text-muted">Rs. <fmt:formatNumber value="${item.unitPrice}" maxFractionDigits="0"/> per serving</div>
                                            <c:if test="${!item.available}">
                                                <span class="fh-badge fh-badge-danger mt-1">Currently Unavailable &mdash; Remove to checkout</span>
                                            </c:if>
                                        </div>
                                    </div>

                                    <div class="d-flex align-items-center gap-3 ms-auto">
                                        <form action="${pageContext.request.contextPath}/cart" method="post"
                                              class="d-inline-flex align-items-center rounded-pill border px-1 py-1 bg-light">
                                            <input type="hidden" name="action" value="update">
                                            <input type="hidden" name="foodId" value="${item.foodItemId}">
                                            <button type="submit" name="quantity" value="${item.quantity - 1}"
                                                    class="btn btn-sm rounded-circle border-0 fw-bold" style="width:30px;height:30px;" aria-label="Decrease quantity">-</button>
                                            <span class="px-2 fw-bold small">${item.quantity}</span>
                                            <button type="submit" name="quantity" value="${item.quantity + 1}"
                                                    class="btn btn-sm rounded-circle border-0 fw-bold" style="width:30px;height:30px;" aria-label="Increase quantity">+</button>
                                        </form>

                                        <div class="fw-bold text-end" style="min-width: 92px;">
                                            Rs. <fmt:formatNumber value="${item.lineTotal}" minFractionDigits="2" maxFractionDigits="2"/>
                                        </div>

                                        <form action="${pageContext.request.contextPath}/cart" method="post">
                                            <input type="hidden" name="action" value="remove">
                                            <input type="hidden" name="foodId" value="${item.foodItemId}">
                                            <button type="submit" class="btn btn-sm btn-outline-danger rounded-3" title="Remove item" aria-label="Remove item">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </form>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>

                <!-- Summary & Coupon -->
                <div class="col-lg-4">
                    <div class="fh-card p-4 mb-3">
                        <h5 class="fw-bold mb-3"><i class="bi bi-ticket-perforated text-primary me-2"></i>Promo Coupon</h5>
                        <c:choose>
                            <c:when test="${appliedCoupon != null}">
                                <div class="alert alert-success rounded-3 d-flex justify-content-between align-items-center py-2 px-3 mb-0">
                                    <div>
                                        <strong><c:out value="${appliedCoupon.code}"/></strong> applied!
                                    </div>
                                    <form action="${pageContext.request.contextPath}/cart" method="post">
                                        <input type="hidden" name="action" value="removeCoupon">
                                        <button type="submit" class="btn btn-sm btn-outline-danger py-0 px-2">Remove</button>
                                    </form>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <form action="${pageContext.request.contextPath}/cart" method="post" class="input-group mb-2">
                                    <input type="hidden" name="action" value="applyCoupon">
                                    <input type="text" id="couponCodeInput" name="couponCode" class="form-control text-uppercase"
                                           placeholder="Enter code (e.g. WELCOME20)">
                                    <button type="submit" class="btn fh-btn-dark">Apply</button>
                                </form>
                                <c:if test="${not empty availableCoupons}">
                                    <div class="small text-muted mt-2 mb-1">Tap a coupon to fill:</div>
                                    <div class="d-flex flex-wrap gap-2">
                                        <c:forEach var="cp" items="${availableCoupons}">
                                            <button type="button" class="fh-badge fh-badge-primary border-0"
                                                    data-coupon-fill="<c:out value='${cp.code}'/>"
                                                    title="<c:out value='${cp.description}'/>">
                                                <i class="bi bi-tag-fill"></i> <c:out value="${cp.code}"/>
                                            </button>
                                        </c:forEach>
                                    </div>
                                </c:if>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="fh-card p-4">
                        <h5 class="fw-bold mb-3">Bill Summary</h5>
                        <div class="d-flex justify-content-between mb-2 small">
                            <span class="text-muted">Item Subtotal</span>
                            <span class="fw-semibold">Rs. <fmt:formatNumber value="${subtotal}" minFractionDigits="2"/></span>
                        </div>
                        <c:if test="${discountAmount > 0}">
                            <div class="d-flex justify-content-between mb-2 small text-success fw-semibold">
                                <span>Coupon Discount</span>
                                <span>- Rs. <fmt:formatNumber value="${discountAmount}" minFractionDigits="2"/></span>
                            </div>
                        </c:if>
                        <div class="d-flex justify-content-between mb-2 small">
                            <span class="text-muted">Delivery (Free above Rs. <fmt:formatNumber value="${freeDeliveryThreshold}" maxFractionDigits="0"/>)</span>
                            <span>
                                <c:choose>
                                    <c:when test="${deliveryFee == 0}">
                                        <span class="text-success fw-bold">FREE</span>
                                    </c:when>
                                    <c:otherwise>Rs. <fmt:formatNumber value="${deliveryFee}" minFractionDigits="2"/></c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                        <div class="d-flex justify-content-between mb-3 small">
                            <span class="text-muted">GST (5%)</span>
                            <span>Rs. <fmt:formatNumber value="${taxAmount}" minFractionDigits="2"/></span>
                        </div>
                        <hr style="border-color: var(--fh-border);">
                        <div class="d-flex justify-content-between fs-5 fw-bold mb-4">
                            <span>To Pay</span>
                            <span class="text-primary">Rs. <fmt:formatNumber value="${grandTotal}" minFractionDigits="2"/></span>
                        </div>
                        <a href="${pageContext.request.contextPath}/checkout" class="fh-btn fh-btn-primary w-100 py-3">
                            Proceed to Checkout <i class="bi bi-arrow-right"></i>
                        </a>
                    </div>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
