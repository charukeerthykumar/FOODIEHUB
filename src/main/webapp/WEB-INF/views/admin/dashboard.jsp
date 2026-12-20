<% request.setAttribute("adminTitle", "Dashboard & Analytics"); request.setAttribute("activeAdminNav", "dashboard"); %>
<%@ include file="/WEB-INF/views/common/admin-sidebar.jspf" %>

<div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
    <div>
        <h2 class="fw-bold mb-0">Restaurant Analytics Dashboard</h2>
        <p class="text-muted small mb-0">Live KPIs computed directly from MySQL records</p>
    </div>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/admin/foods" class="fh-btn fh-btn-outline fh-btn-sm">
            <i class="bi bi-plus-circle"></i> Add Dish
        </a>
        <a href="${pageContext.request.contextPath}/admin/orders" class="fh-btn fh-btn-primary fh-btn-sm">
            <i class="bi bi-bag-check"></i> Manage Live Orders
        </a>
    </div>
</div>

<!-- KPI Cards -->
<div class="row g-3 mb-4">
    <div class="col-sm-6 col-xl-3">
        <div class="fh-card p-3 p-md-4 h-100">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <small class="text-muted fw-semibold">Total Revenue</small>
                    <h3 class="fw-bold mt-1 mb-1">Rs. <fmt:formatNumber value="${stats.totalRevenue}" minFractionDigits="2"/></h3>
                    <small class="text-success fw-semibold">Excluding cancelled orders</small>
                </div>
                <span class="fh-kpi-icon" style="background:var(--fh-primary-soft);color:var(--fh-primary-dark);"><i class="bi bi-currency-rupee"></i></span>
            </div>
        </div>
    </div>
    <div class="col-sm-6 col-xl-3">
        <div class="fh-card p-3 p-md-4 h-100">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <small class="text-muted fw-semibold">Total Orders</small>
                    <h3 class="fw-bold mt-1 mb-1">${stats.totalOrders}</h3>
                    <small class="text-warning fw-semibold">${stats.pendingOrders} active &bull; ${stats.completedOrders} delivered</small>
                </div>
                <span class="fh-kpi-icon" style="background:#FEF3C7;color:#92400E;"><i class="bi bi-bag-check-fill"></i></span>
            </div>
        </div>
    </div>
    <div class="col-sm-6 col-xl-3">
        <div class="fh-card p-3 p-md-4 h-100">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <small class="text-muted fw-semibold">Registered Customers</small>
                    <h3 class="fw-bold mt-1 mb-1">${stats.totalCustomers}</h3>
                    <small class="text-muted">Active customer base</small>
                </div>
                <span class="fh-kpi-icon" style="background:var(--fh-green-soft);color:#35522D;"><i class="bi bi-people-fill"></i></span>
            </div>
        </div>
    </div>
    <div class="col-sm-6 col-xl-3">
        <div class="fh-card p-3 p-md-4 h-100">
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <small class="text-muted fw-semibold">Menu Catalog</small>
                    <h3 class="fw-bold mt-1 mb-1">${stats.totalFoodItems} Dishes</h3>
                    <small class="text-muted">Across ${stats.totalCategories} categories</small>
                </div>
                <span class="fh-kpi-icon" style="background:#E0F2FE;color:#075985;"><i class="bi bi-egg-fried"></i></span>
            </div>
        </div>
    </div>
</div>

<!-- Chart.js Analytics -->
<div class="row g-4 mb-4">
    <div class="col-lg-6">
        <div class="fh-card p-4 h-100">
            <h5 class="fw-bold mb-3">7-Day Revenue Trend</h5>
            <canvas id="revenueChart" height="170"></canvas>
        </div>
    </div>
    <div class="col-lg-3">
        <div class="fh-card p-4 h-100">
            <h5 class="fw-bold mb-3">Order Status</h5>
            <canvas id="statusChart" height="220"></canvas>
        </div>
    </div>
    <div class="col-lg-3">
        <div class="fh-card p-4 h-100">
            <h5 class="fw-bold mb-3">Sales by Category</h5>
            <canvas id="categoryChart" height="220"></canvas>
        </div>
    </div>
</div>

<!-- Recent Orders & Best Sellers -->
<div class="row g-4">
    <div class="col-lg-7">
        <div class="fh-card p-4">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h5 class="fw-bold mb-0">Recent Orders</h5>
                <a href="${pageContext.request.contextPath}/admin/orders" class="small text-primary fw-semibold">View All &rarr;</a>
            </div>
            <div class="table-responsive">
                <table class="table table-sm align-middle mb-0">
                    <thead class="table-light">
                    <tr>
                        <th>Order #</th>
                        <th>Customer</th>
                        <th>Total</th>
                        <th>Status</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="ord" items="${recentOrders}">
                        <tr>
                            <td class="fw-bold"><c:out value="${ord.orderNumber}"/></td>
                            <td><c:out value="${ord.customerName}"/></td>
                            <td class="fw-semibold">Rs. <fmt:formatNumber value="${ord.totalAmount}" minFractionDigits="2"/></td>
                            <td>
                                <span class="fh-badge ${ord.orderStatus == 'DELIVERED' ? 'fh-badge-success' : (ord.orderStatus == 'CANCELLED' ? 'fh-badge-danger' : 'fh-badge-primary')}">
                                    <c:out value="${ord.orderStatus}"/>
                                </span>
                            </td>
                            <td><a href="${pageContext.request.contextPath}/admin/orders?id=${ord.id}" class="btn btn-sm btn-outline-dark rounded-3">Inspect</a></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div class="col-lg-5">
        <div class="fh-card p-4">
            <h5 class="fw-bold mb-3">Top Best-Selling Dishes</h5>
            <div class="d-grid gap-3">
                <c:forEach var="dish" items="${bestSellers}">
                    <div class="d-flex justify-content-between align-items-center border-bottom pb-2" style="border-color: var(--fh-border) !important;">
                        <div>
                            <div class="fw-bold small"><c:out value="${dish.name}"/></div>
                            <small class="text-muted"><c:out value="${dish.categoryName}"/> &bull; Rs. <fmt:formatNumber value="${dish.price}" maxFractionDigits="0"/></small>
                        </div>
                        <span class="fh-badge fh-badge-success">${dish.orderCount} sold</span>
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
</div>

<script>
    (function () {
        const dailyLabels = ${not empty dailyLabelsJson ? dailyLabelsJson : '[]'};
        const dailyValues = ${not empty dailyValuesJson ? dailyValuesJson : '[]'};
        const statusLabels = ${not empty statusLabelsJson ? statusLabelsJson : '[]'};
        const statusValues = ${not empty statusValuesJson ? statusValuesJson : '[]'};
        const catLabels = ${not empty categoryLabelsJson ? categoryLabelsJson : '[]'};
        const catValues = ${not empty categoryValuesJson ? categoryValuesJson : '[]'};

        if (typeof Chart !== 'undefined') {
            new Chart(document.getElementById('revenueChart'), {
                type: 'line',
                data: {
                    labels: dailyLabels,
                    datasets: [{
                        label: 'Daily Revenue (Rs.)',
                        data: dailyValues,
                        borderColor: '#E87843',
                        backgroundColor: 'rgba(232, 120, 67, 0.16)',
                        fill: true,
                        tension: 0.35
                    }]
                },
                options: { responsive: true, plugins: { legend: { display: false } } }
            });

            new Chart(document.getElementById('statusChart'), {
                type: 'doughnut',
                data: {
                    labels: statusLabels,
                    datasets: [{
                        data: statusValues,
                        backgroundColor: ['#E87843', '#EAB308', '#3B82F6', '#8B5CF6', '#6E8B65', '#DC2626']
                    }]
                },
                options: { responsive: true }
            });

            new Chart(document.getElementById('categoryChart'), {
                type: 'bar',
                data: {
                    labels: catLabels,
                    datasets: [{
                        label: 'Sales (Rs.)',
                        data: catValues,
                        backgroundColor: '#292522',
                        borderRadius: 8
                    }]
                },
                options: { responsive: true, plugins: { legend: { display: false } } }
            });
        }
    })();
</script>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
