<% request.setAttribute("pageTitle", "Secure Checkout | FoodieHub"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="container py-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
            <span class="fh-badge fh-badge-primary mb-1">Almost There</span>
            <h1 class="fw-bold mb-0">Checkout &amp; Order Review</h1>
        </div>
        <a href="${pageContext.request.contextPath}/cart" class="fh-btn fh-btn-outline fh-btn-sm">
            <i class="bi bi-arrow-left"></i> Back to Cart
        </a>
    </div>

    <div class="row g-4">
        <div class="col-lg-8">
            <!-- Quick Add Address Form if customer has none yet -->
            <c:if test="${empty addresses}">
                <div class="fh-card p-4 mb-4 border-warning">
                    <h5 class="fw-bold mb-2"><i class="bi bi-geo-alt-fill text-primary me-2"></i>Add a Delivery Address First</h5>
                    <p class="small text-muted mb-3">Save your address below to continue placing your order.</p>
                    <form action="${pageContext.request.contextPath}/profile" method="post" class="row g-2">
                        <input type="hidden" name="action" value="addAddress">
                        <input type="hidden" name="redirect" value="checkout">
                        <input type="hidden" name="isDefault" value="true">
                        <div class="col-md-4"><input type="text" name="label" class="form-control" value="Home" placeholder="Label" required></div>
                        <div class="col-md-4"><input type="text" name="recipientName" class="form-control" value="<c:out value='${sessionScope.sessionCustomer.fullName}'/>" placeholder="Recipient" required></div>
                        <div class="col-md-4"><input type="text" name="phone" class="form-control" value="<c:out value='${sessionScope.sessionCustomer.phone}'/>" placeholder="Phone" required></div>
                        <div class="col-12"><input type="text" name="streetAddress" class="form-control" placeholder="Street Address / Flat / Building" required></div>
                        <div class="col-md-4"><input type="text" name="landmark" class="form-control" placeholder="Landmark (optional)"></div>
                        <div class="col-md-3"><input type="text" name="city" class="form-control" placeholder="City" required></div>
                        <div class="col-md-3"><input type="text" name="state" class="form-control" placeholder="State" required></div>
                        <div class="col-md-2"><input type="text" name="postalCode" class="form-control" placeholder="PIN" required></div>
                        <div class="col-12 mt-2"><button type="submit" class="fh-btn fh-btn-dark fh-btn-sm">Save Address &amp; Continue</button></div>
                    </form>
                </div>
            </c:if>

            <form id="checkoutForm" action="${pageContext.request.contextPath}/checkout" method="post">
                <input type="hidden" id="paymentOutcomeInput" name="paymentOutcome" value="">
                <!-- Delivery Address Selection -->
                <div class="fh-card p-4 mb-4">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h5 class="fw-bold mb-0"><i class="bi bi-geo-alt-fill text-primary me-2"></i>1. Select Delivery Address</h5>
                        <a href="${pageContext.request.contextPath}/profile" class="small fw-semibold text-primary">+ Manage Addresses</a>
                    </div>
                    <c:choose>
                        <c:when test="${empty addresses}">
                            <div class="text-muted small">Please save a delivery address above before placing your order.</div>
                        </c:when>
                        <c:otherwise>
                            <div class="row g-3">
                                <c:forEach var="addr" items="${addresses}" varStatus="st">
                                    <div class="col-md-6">
                                        <label class="d-block p-3 fh-select-card h-100">
                                            <div class="form-check">
                                                <input class="form-check-input" type="radio" name="addressId" value="${addr.id}"
                                                       ${addr.defaultAddress || st.first ? 'checked' : ''} required>
                                                <span class="fw-bold"><c:out value="${addr.label}"/></span>
                                                <c:if test="${addr.defaultAddress}">
                                                    <span class="fh-badge fh-badge-success ms-1">Default</span>
                                                </c:if>
                                            </div>
                                            <div class="small fw-semibold mt-2"><c:out value="${addr.recipientName}"/> &bull; <c:out value="${addr.phone}"/></div>
                                            <div class="small text-muted mt-1"><c:out value="${addr.formattedAddress}"/></div>
                                        </label>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Payment Mode -->
                <div class="fh-card p-4 mb-4">
                    <h5 class="fw-bold mb-3"><i class="bi bi-credit-card-2-front-fill text-primary me-2"></i>2. Payment Method</h5>
                    <div class="row g-3">
                        <div class="col-md-6">
                            <label class="d-block p-3 fh-select-card h-100">
                                <div class="form-check">
                                    <input class="form-check-input" type="radio" name="paymentMethod" value="COD" checked>
                                    <span class="fw-bold">Cash on Delivery (COD)</span>
                                </div>
                                <div class="small text-muted mt-2">Pay in cash or UPI directly at your doorstep upon delivery.</div>
                            </label>
                        </div>
                        <div class="col-md-6">
                            <label class="d-block p-3 fh-select-card h-100">
                                <div class="form-check">
                                    <input class="form-check-input" type="radio" name="paymentMethod" value="SIMULATED_ONLINE">
                                    <span class="fw-bold">Simulated Online Payment</span>
                                    <span class="fh-badge fh-badge-info ms-1">Payment Simulation</span>
                                </div>
                                <div class="small text-muted mt-2">
                                    This is a simulated payment. No real money will be charged.
                                </div>
                            </label>
                        </div>
                    </div>
                </div>

                <!-- Instructions -->
                <div class="fh-card p-4 mb-4">
                    <h5 class="fw-bold mb-2"><i class="bi bi-chat-left-text text-primary me-2"></i>3. Cooking or Delivery Notes (Optional)</h5>
                    <textarea name="specialInstructions" rows="2" class="form-control" maxlength="300"
                              placeholder="e.g., Less spicy, leave at security desk, no cutlery..."></textarea>
                </div>

                <button type="submit" class="fh-btn fh-btn-primary w-100 py-3 fs-5" ${empty addresses ? 'disabled' : ''}>
                    <i class="bi bi-lock-fill"></i> Place Order &bull; Rs. <fmt:formatNumber value="${grandTotal}" minFractionDigits="2"/>
                </button>
            </form>
        </div>

        <!-- Order Summary Sidebar -->
        <div class="col-lg-4">
            <div class="fh-card p-4">
                <h5 class="fw-bold mb-3">Order Summary (${cartItems.size()} items)</h5>
                <div class="d-grid gap-2 mb-3">
                    <c:forEach var="ci" items="${cartItems}">
                        <div class="d-flex justify-content-between small">
                            <span>${ci.quantity} &times; <c:out value="${ci.foodName}"/></span>
                            <span class="fw-semibold">Rs. <fmt:formatNumber value="${ci.lineTotal}" minFractionDigits="2"/></span>
                        </div>
                    </c:forEach>
                </div>
                <hr style="border-color: var(--fh-border);">
                <div class="d-flex justify-content-between small mb-1">
                    <span class="text-muted">Subtotal</span>
                    <span>Rs. <fmt:formatNumber value="${subtotal}" minFractionDigits="2"/></span>
                </div>
                <c:if test="${discountAmount > 0}">
                    <div class="d-flex justify-content-between small text-success fw-semibold mb-1">
                        <span>Discount (<c:out value="${appliedCoupon.code}"/>)</span>
                        <span>- Rs. <fmt:formatNumber value="${discountAmount}" minFractionDigits="2"/></span>
                    </div>
                </c:if>
                <div class="d-flex justify-content-between small mb-1">
                    <span class="text-muted">Delivery</span>
                    <span>
                        <c:choose>
                            <c:when test="${deliveryFee == 0}"><span class="text-success fw-bold">FREE</span></c:when>
                            <c:otherwise>Rs. <fmt:formatNumber value="${deliveryFee}" minFractionDigits="2"/></c:otherwise>
                        </c:choose>
                    </span>
                </div>
                <div class="d-flex justify-content-between small mb-2">
                    <span class="text-muted">GST (5%)</span>
                    <span>Rs. <fmt:formatNumber value="${taxAmount}" minFractionDigits="2"/></span>
                </div>
                <hr style="border-color: var(--fh-border);">
                <div class="d-flex justify-content-between fs-5 fw-bold">
                    <span>Total Payable</span>
                    <span class="text-primary">Rs. <fmt:formatNumber value="${grandTotal}" minFractionDigits="2"/></span>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Payment Simulation Modal -->
<div class="modal fade" id="paymentSimModal" tabindex="-1" aria-labelledby="paymentSimModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content rounded-4 border-0 shadow">
            <div class="modal-header border-0 pb-0">
                <div>
                    <span class="fh-badge fh-badge-info mb-1">Payment Simulation</span>
                    <h5 class="modal-title fw-bold" id="paymentSimModalLabel">Confirm Simulated Online Payment</h5>
                </div>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <div class="alert alert-light border rounded-3 small mb-3">
                    <i class="bi bi-info-circle-fill text-primary me-1"></i>
                    <strong>This is a simulated payment. No real money will be charged.</strong>
                </div>
                <div class="d-flex justify-content-between align-items-center p-3 rounded-3 mb-2" style="background: var(--fh-bg-warm);">
                    <span class="fw-semibold">Simulated Order Amount</span>
                    <span class="fs-5 fw-bold text-primary">Rs. <fmt:formatNumber value="${grandTotal}" minFractionDigits="2"/></span>
                </div>
                <p class="small text-muted mb-0">
                    Choose an outcome below to test how FoodieHub handles successful or failed online payments before placing your order.
                </p>
            </div>
            <div class="modal-footer border-0 pt-0 d-flex flex-wrap gap-2">
                <button type="button" id="simCancelBtn" class="fh-btn fh-btn-outline fh-btn-sm" data-bs-dismiss="modal">
                    Cancel
                </button>
                <button type="button" id="simFailBtn" class="btn btn-outline-danger rounded-3 btn-sm fw-semibold">
                    Simulate Failed Payment
                </button>
                <button type="button" id="simSuccessBtn" class="fh-btn fh-btn-primary fh-btn-sm ms-auto">
                    <i class="bi bi-check2-circle"></i> Simulate Successful Payment
                </button>
            </div>
        </div>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        const form = document.getElementById('checkoutForm');
        const outcomeInput = document.getElementById('paymentOutcomeInput');
        const modalEl = document.getElementById('paymentSimModal');
        if (!form || !outcomeInput || !modalEl) return;

        let simModal = null;
        if (typeof bootstrap !== 'undefined' && bootstrap.Modal) {
            simModal = new bootstrap.Modal(modalEl);
        }

        form.addEventListener('submit', function (e) {
            const selected = form.querySelector('input[name="paymentMethod"]:checked');
            if (selected && selected.value === 'SIMULATED_ONLINE' && !outcomeInput.value) {
                e.preventDefault();
                if (simModal) {
                    simModal.show();
                } else {
                    outcomeInput.value = window.confirm('This is a simulated payment. No real money will be charged.\n\nPress OK to simulate a successful payment, or Cancel to abort.')
                        ? 'SUCCESS' : 'FAILED';
                    if (outcomeInput.value === 'SUCCESS') {
                        form.submit();
                    }
                }
            }
        });

        const successBtn = document.getElementById('simSuccessBtn');
        const failBtn = document.getElementById('simFailBtn');
        const cancelBtn = document.getElementById('simCancelBtn');

        if (successBtn) {
            successBtn.addEventListener('click', function () {
                outcomeInput.value = 'SUCCESS';
                if (simModal) simModal.hide();
                form.submit();
            });
        }

        if (failBtn) {
            failBtn.addEventListener('click', function () {
                outcomeInput.value = 'FAILED';
                if (simModal) simModal.hide();
                form.submit();
            });
        }

        if (cancelBtn) {
            cancelBtn.addEventListener('click', function () {
                outcomeInput.value = '';
                if (window.fhShowToast) {
                    window.fhShowToast('Simulated payment cancelled. No order was placed.', 'error');
                }
            });
        }
    });
</script>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
