<% request.setAttribute("pageTitle", "My Profile & Addresses | FoodieHub"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="container py-4">
    <div class="fh-card p-4 mb-4 border-0" style="background: linear-gradient(120deg, #FAF2E8 0%, #FDF0E8 100%);">
        <div class="d-flex flex-wrap align-items-center justify-content-between gap-3">
            <div class="d-flex align-items-center gap-3">
                <div class="fh-brand-icon" style="width:52px;height:52px;font-size:1.45rem;border-radius:16px;">
                    <i class="bi bi-person-fill"></i>
                </div>
                <div>
                    <h2 class="fw-bold mb-0"><c:out value="${sessionScope.sessionCustomer.fullName}"/></h2>
                    <div class="small text-muted"><c:out value="${sessionScope.sessionCustomer.email}"/> &bull; <c:out value="${sessionScope.sessionCustomer.phone}"/></div>
                </div>
            </div>
            <div class="d-flex gap-2">
                <a href="${pageContext.request.contextPath}/orders" class="fh-btn fh-btn-outline fh-btn-sm"><i class="bi bi-receipt"></i> My Orders</a>
                <a href="${pageContext.request.contextPath}/favorites" class="fh-btn fh-btn-dark fh-btn-sm"><i class="bi bi-heart"></i> Wishlist</a>
            </div>
        </div>
    </div>

    <div class="row g-4">
        <!-- Profile & Password Column -->
        <div class="col-lg-5 d-grid gap-4 align-content-start">
            <div class="fh-card p-4">
                <h5 class="fw-bold mb-3"><i class="bi bi-person-badge me-2 text-primary"></i>Edit Profile</h5>
                <form action="${pageContext.request.contextPath}/profile" method="post">
                    <input type="hidden" name="action" value="updateProfile">
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Full Name</label>
                        <input type="text" name="fullName" class="form-control" required
                               value="<c:out value='${sessionScope.sessionCustomer.fullName}'/>">
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Email Address (Read-Only)</label>
                        <input type="email" class="form-control bg-light" disabled
                               value="<c:out value='${sessionScope.sessionCustomer.email}'/>">
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Phone Number</label>
                        <input type="text" name="phone" class="form-control" required
                               value="<c:out value='${sessionScope.sessionCustomer.phone}'/>">
                    </div>
                    <button type="submit" class="fh-btn fh-btn-dark w-100">Save Profile</button>
                </form>
            </div>

            <div class="fh-card p-4">
                <h5 class="fw-bold mb-3"><i class="bi bi-shield-lock me-2 text-primary"></i>Change Password</h5>
                <form action="${pageContext.request.contextPath}/profile" method="post">
                    <input type="hidden" name="action" value="changePassword">
                    <div class="mb-2">
                        <label class="form-label small fw-semibold">Current Password</label>
                        <div class="input-group">
                            <input type="password" id="curPw" name="currentPassword" class="form-control" required>
                            <button class="btn btn-outline-secondary fh-pw-toggle" type="button" data-target="curPw" aria-label="Show password"><i class="bi bi-eye"></i></button>
                        </div>
                    </div>
                    <div class="mb-2">
                        <label class="form-label small fw-semibold">New Password</label>
                        <div class="input-group">
                            <input type="password" id="newPw" name="newPassword" class="form-control" required minlength="6">
                            <button class="btn btn-outline-secondary fh-pw-toggle" type="button" data-target="newPw" aria-label="Show password"><i class="bi bi-eye"></i></button>
                        </div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Confirm New Password</label>
                        <div class="input-group">
                            <input type="password" id="confPw" name="confirmPassword" class="form-control" required minlength="6">
                            <button class="btn btn-outline-secondary fh-pw-toggle" type="button" data-target="confPw" aria-label="Show password"><i class="bi bi-eye"></i></button>
                        </div>
                    </div>
                    <button type="submit" class="fh-btn fh-btn-outline w-100">Update Password</button>
                </form>
            </div>
        </div>

        <!-- Addresses Column -->
        <div class="col-lg-7">
            <div class="fh-card p-4 mb-4">
                <h5 class="fw-bold mb-3"><i class="bi bi-geo-alt-fill me-2 text-primary"></i>Saved Delivery Addresses</h5>
                <c:choose>
                    <c:when test="${empty addresses}">
                        <div class="p-4 rounded-3 border text-center text-muted">
                            No saved addresses yet. Add your first delivery address below.
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="d-grid gap-3">
                            <c:forEach var="addr" items="${addresses}">
                                <div class="p-3 rounded-4 border ${addr.defaultAddress ? 'border-primary' : ''}"
                                     style="${addr.defaultAddress ? 'background: var(--fh-primary-soft); border-color: var(--fh-primary) !important;' : ''}">
                                    <div class="d-flex flex-wrap justify-content-between align-items-start gap-2">
                                        <div>
                                            <span class="fh-badge fh-badge-dark me-1"><c:out value="${addr.label}"/></span>
                                            <c:if test="${addr.defaultAddress}">
                                                <span class="fh-badge fh-badge-success">Default</span>
                                            </c:if>
                                            <div class="fw-bold mt-2"><c:out value="${addr.recipientName}"/> &bull; <c:out value="${addr.phone}"/></div>
                                            <div class="small text-muted"><c:out value="${addr.formattedAddress}"/></div>
                                        </div>
                                        <div class="d-flex gap-2">
                                            <c:if test="${!addr.defaultAddress}">
                                                <form action="${pageContext.request.contextPath}/profile" method="post">
                                                    <input type="hidden" name="action" value="setDefaultAddress">
                                                    <input type="hidden" name="addressId" value="${addr.id}">
                                                    <button type="submit" class="fh-btn fh-btn-outline fh-btn-sm">Set Default</button>
                                                </form>
                                            </c:if>
                                            <form action="${pageContext.request.contextPath}/profile" method="post">
                                                <input type="hidden" name="action" value="deleteAddress">
                                                <input type="hidden" name="addressId" value="${addr.id}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger rounded-3" aria-label="Delete address">
                                                    <i class="bi bi-trash"></i>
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

            <div class="fh-card p-4">
                <h5 class="fw-bold mb-3"><i class="bi bi-plus-circle me-2 text-primary"></i>Add New Delivery Address</h5>
                <form action="${pageContext.request.contextPath}/profile" method="post" class="row g-3">
                    <input type="hidden" name="action" value="addAddress">
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Label</label>
                        <select name="label" class="form-select">
                            <option value="Home">Home</option>
                            <option value="Office">Office</option>
                            <option value="Other">Other</option>
                        </select>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Recipient Name</label>
                        <input type="text" name="recipientName" class="form-control" required
                               value="<c:out value='${sessionScope.sessionCustomer.fullName}'/>">
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Phone</label>
                        <input type="text" name="phone" class="form-control" required
                               value="<c:out value='${sessionScope.sessionCustomer.phone}'/>">
                    </div>
                    <div class="col-12">
                        <label class="form-label small fw-semibold">Street Address / Flat / Building</label>
                        <input type="text" name="streetAddress" class="form-control" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label small fw-semibold">Landmark</label>
                        <input type="text" name="landmark" class="form-control">
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">City</label>
                        <input type="text" name="city" class="form-control" required>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label small fw-semibold">State</label>
                        <input type="text" name="state" class="form-control" required>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label small fw-semibold">PIN Code</label>
                        <input type="text" name="postalCode" class="form-control" required>
                    </div>
                    <div class="col-12 d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" name="isDefault" id="addrDefault" checked>
                            <label class="form-check-label small" for="addrDefault">Set as default address</label>
                        </div>
                        <button type="submit" class="fh-btn fh-btn-primary">Save Address</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
