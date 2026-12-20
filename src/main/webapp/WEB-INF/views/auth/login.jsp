<% request.setAttribute("pageTitle", "Customer Login | FoodieHub"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="container py-5">
    <div class="row justify-content-center align-items-center g-4">
        <div class="col-lg-5 d-none d-lg-block">
            <div class="fh-card p-5 border-0 text-white" style="background: linear-gradient(145deg, #292522 0%, #5C2816 65%, #C95B2B 100%);">
                <span class="fh-badge fh-badge-warning mb-3"><i class="bi bi-fire"></i> FoodieHub Kitchen</span>
                <h2 class="fw-bold text-white mb-3">Hot meals, saved favorites, effortless reorders.</h2>
                <p class="small mb-4" style="color: #F5E6DC;">
                    Sign in to access your saved delivery addresses, wishlist dishes, live order status updates, and verified coupon savings.
                </p>
                <img src="${pageContext.request.contextPath}/assets/images/foods/truffle-margherita-pizza.jpg"
                     onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/hero-feast.svg';"
                     alt="Truffle Margherita Pizza" class="img-fluid rounded-4 shadow" style="height:210px;width:100%;object-fit:cover;">
            </div>
        </div>

        <div class="col-md-8 col-lg-5">
            <div class="fh-card p-4 p-md-5">
                <div class="mb-4">
                    <span class="fh-badge fh-badge-primary mb-2">Welcome Back</span>
                    <h2 class="fw-bold mb-1">Sign in to FoodieHub</h2>
                    <p class="text-muted small mb-0">Order your favorite dishes and track deliveries</p>
                </div>

                <form action="${pageContext.request.contextPath}/login" method="post">
                    <input type="hidden" name="next" value="<c:out value='${param.next}'/>">
                    <div class="mb-3">
                        <label class="form-label fw-semibold small">Email Address</label>
                        <div class="input-group">
                            <span class="input-group-text bg-white"><i class="bi bi-envelope text-muted"></i></span>
                            <input type="email" name="email" class="form-control form-control-lg" required
                                   value="<c:out value='${rememberedEmail}'/>" placeholder="you@example.com">
                        </div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-semibold small">Password</label>
                        <div class="input-group">
                            <span class="input-group-text bg-white"><i class="bi bi-lock text-muted"></i></span>
                            <input type="password" id="loginPassword" name="password" class="form-control form-control-lg" required
                                   placeholder="Enter your password">
                            <button class="btn btn-outline-secondary fh-pw-toggle" type="button" data-target="loginPassword" aria-label="Show password">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                    </div>
                    <div class="d-flex justify-content-between align-items-center mb-4">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" name="rememberMe" id="rememberMe" checked>
                            <label class="form-check-label small" for="rememberMe">Remember me (14 days)</label>
                        </div>
                        <a href="${pageContext.request.contextPath}/admin/login" class="small text-primary fw-semibold">Admin Portal &rarr;</a>
                    </div>
                    <button type="submit" class="fh-btn fh-btn-primary w-100 py-3">
                        <i class="bi bi-box-arrow-in-right"></i> Sign In
                    </button>
                </form>

                <div class="p-3 rounded-3 border bg-light mt-4 mb-3 small">
                    <strong>Demo Customer Account:</strong><br>
                    Email: <code>customer@foodiehub.local</code> &bull; Password: <code>Customer@123</code>
                </div>

                <p class="text-center text-muted small mb-0">
                    New to FoodieHub? <a href="${pageContext.request.contextPath}/register" class="fw-bold text-primary">Create an account</a>
                </p>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
