<% request.setAttribute("adminTitle", "Manage Coupons"); request.setAttribute("activeAdminNav", "coupons"); %>
<%@ include file="/WEB-INF/views/common/admin-sidebar.jspf" %>

<h2 class="fw-bold mb-4">Coupon &amp; Promotion Management</h2>

<div class="row g-4">
    <div class="col-lg-4">
        <div class="fh-card p-4">
            <h5 class="fw-bold mb-3">Create Coupon</h5>
            <form action="${pageContext.request.contextPath}/admin/coupons" method="post">
                <input type="hidden" name="action" value="create">
                <div class="mb-2">
                    <label class="form-label small fw-semibold">Code</label>
                    <input type="text" name="code" class="form-control text-uppercase" required placeholder="e.g. SAVE25">
                </div>
                <div class="mb-2">
                    <label class="form-label small fw-semibold">Description</label>
                    <input type="text" name="description" class="form-control" required placeholder="25% off up to Rs. 150">
                </div>
                <div class="row g-2 mb-2">
                    <div class="col-6">
                        <label class="form-label small fw-semibold">Type</label>
                        <select name="discountType" class="form-select">
                            <option value="PERCENTAGE">PERCENTAGE (%)</option>
                            <option value="FLAT">FLAT (Rs.)</option>
                        </select>
                    </div>
                    <div class="col-6">
                        <label class="form-label small fw-semibold">Value</label>
                        <input type="number" step="0.01" name="discountValue" class="form-control" required>
                    </div>
                </div>
                <div class="row g-2 mb-2">
                    <div class="col-6">
                        <label class="form-label small fw-semibold">Min Order (Rs.)</label>
                        <input type="number" step="0.01" name="minOrderAmount" class="form-control" value="299">
                    </div>
                    <div class="col-6">
                        <label class="form-label small fw-semibold">Max Discount</label>
                        <input type="number" step="0.01" name="maxDiscountAmount" class="form-control" value="150">
                    </div>
                </div>
                <div class="row g-2 mb-3">
                    <div class="col-6">
                        <label class="form-label small fw-semibold">Usage Limit</label>
                        <input type="number" name="usageLimit" class="form-control" value="1000">
                    </div>
                    <div class="col-6">
                        <label class="form-label small fw-semibold">Valid Until</label>
                        <input type="date" name="validUntil" class="form-control">
                    </div>
                </div>
                <button type="submit" class="fh-btn fh-btn-primary w-100">Create Coupon</button>
            </form>
        </div>
    </div>

    <div class="col-lg-8">
        <div class="fh-card p-4">
            <h5 class="fw-bold mb-3">All Coupons</h5>
            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead class="table-light">
                    <tr>
                        <th>Code</th>
                        <th>Discount</th>
                        <th>Min Order</th>
                        <th>Used</th>
                        <th>Status</th>
                        <th class="text-end">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="cp" items="${coupons}">
                        <tr>
                            <td>
                                <div class="fw-bold"><c:out value="${cp.code}"/></div>
                                <small class="text-muted"><c:out value="${cp.description}"/></small>
                            </td>
                            <td>${cp.discountValue} ${cp.discountType == 'PERCENTAGE' ? '%' : 'Rs.'}</td>
                            <td>Rs. ${cp.minOrderAmount}</td>
                            <td>${cp.usedCount} / ${cp.usageLimit}</td>
                            <td>
                                <span class="fh-badge ${cp.active ? 'fh-badge-success' : 'fh-badge-danger'}">
                                    ${cp.active ? 'Active' : 'Disabled'}
                                </span>
                            </td>
                            <td class="text-end">
                                <form action="${pageContext.request.contextPath}/admin/coupons" method="post" class="d-inline">
                                    <input type="hidden" name="action" value="toggle">
                                    <input type="hidden" name="id" value="${cp.id}">
                                    <input type="hidden" name="active" value="${!cp.active}">
                                    <button type="submit" class="btn btn-sm btn-outline-dark rounded-3">${cp.active ? 'Disable' : 'Enable'}</button>
                                </form>
                                <form action="${pageContext.request.contextPath}/admin/coupons" method="post" class="d-inline">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="${cp.id}">
                                    <button type="submit" class="btn btn-sm btn-outline-danger rounded-3" onclick="return confirm('Delete coupon?');">Delete</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
