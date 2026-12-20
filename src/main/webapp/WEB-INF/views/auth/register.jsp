<% request.setAttribute("pageTitle", "Create Account | FoodieHub"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="container py-5">
    <div class="row justify-content-center align-items-center g-4">
        <div class="col-lg-5 d-none d-lg-block">
            <div class="fh-card p-5 border-0 text-white" style="background: linear-gradient(145deg, #292522 0%, #4E6846 100%);">
                <span class="fh-badge fh-badge-warning mb-3"><i class="bi bi-sparkles"></i> Join FoodieHub</span>
                <h2 class="fw-bold text-white mb-3">Fresh flavors delivered to your door.</h2>
                <p class="small mb-4" style="color: #E7F0E4;">
                    Create your free customer account in seconds to unlock saved delivery addresses, wishlist curation, and seamless order tracking.
                </p>
                <img src="${pageContext.request.contextPath}/assets/images/foods/crispy-paneer-peri-peri-burger.jpg"
                     onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/hero-feast.svg';"
                     alt="Crispy Paneer Burger" class="img-fluid rounded-4 shadow" style="height:210px;width:100%;object-fit:cover;">
            </div>
        </div>

        <div class="col-md-8 col-lg-5">
            <div class="fh-card p-4 p-md-5">
                <div class="mb-4">
                    <span class="fh-badge fh-badge-primary mb-2">Get Started</span>
                    <h2 class="fw-bold mb-1">Create Customer Account</h2>
                    <p class="text-muted small mb-0">Fast checkout, saved addresses, and live status tracking</p>
                </div>

                <form action="${pageContext.request.contextPath}/register" method="post">
                    <div class="mb-3">
                        <label class="form-label fw-semibold small">Full Name</label>
                        <div class="input-group">
                            <span class="input-group-text bg-white"><i class="bi bi-person text-muted"></i></span>
                            <input type="text" name="fullName" class="form-control" required minlength="2" maxlength="100"
                                   value="<c:out value='${formFullName}'/>" placeholder="e.g., Ananya Sharma">
                        </div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-semibold small">Email Address</label>
                        <div class="input-group">
                            <span class="input-group-text bg-white"><i class="bi bi-envelope text-muted"></i></span>
                            <input type="email" name="email" class="form-control" required
                                   value="<c:out value='${formEmail}'/>" placeholder="you@example.com">
                        </div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-semibold small">Phone Number</label>
                        <div class="input-group">
                            <span class="input-group-text bg-white"><i class="bi bi-telephone text-muted"></i></span>
                            <input type="tel" name="phone" class="form-control" required
                                   value="<c:out value='${formPhone}'/>" placeholder="+91 98765 43210">
                        </div>
                    </div>
                    <div class="row g-2 mb-4">
                        <div class="col-md-6">
                            <label class="form-label fw-semibold small">Password</label>
                            <div class="input-group">
                                <input type="password" id="regPassword" name="password" class="form-control" required minlength="6" placeholder="Min 6 chars">
                                <button class="btn btn-outline-secondary fh-pw-toggle" type="button" data-target="regPassword" aria-label="Show password">
                                    <i class="bi bi-eye"></i>
                                </button>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold small">Confirm Password</label>
                            <div class="input-group">
                                <input type="password" id="regConfirmPassword" name="confirmPassword" class="form-control" required minlength="6" placeholder="Repeat password">
                                <button class="btn btn-outline-secondary fh-pw-toggle" type="button" data-target="regConfirmPassword" aria-label="Show password">
                                    <i class="bi bi-eye"></i>
                                </button>
                            </div>
                        </div>
                    </div>
                    <button type="submit" class="fh-btn fh-btn-primary w-100 py-3">
                        <i class="bi bi-person-plus"></i> Create Account
                    </button>
                </form>

                <p class="text-center text-muted small mt-4 mb-0">
                    Already registered? <a href="${pageContext.request.contextPath}/login" class="fw-bold text-primary">Sign In</a>
                </p>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
