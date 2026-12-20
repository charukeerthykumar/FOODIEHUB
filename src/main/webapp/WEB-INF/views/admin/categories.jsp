<% request.setAttribute("adminTitle", "Manage Categories"); request.setAttribute("activeAdminNav", "categories"); %>
<%@ include file="/WEB-INF/views/common/admin-sidebar.jspf" %>

<h2 class="fw-bold mb-4">Category Management</h2>

<div class="row g-4">
    <div class="col-lg-4">
        <div class="fh-card p-4">
            <h5 class="fw-bold mb-3">${editCategory != null ? 'Edit Category' : 'Add Category'}</h5>
            <form action="${pageContext.request.contextPath}/admin/categories" method="post">
                <input type="hidden" name="action" value="save">
                <input type="hidden" name="id" value="${editCategory != null ? editCategory.id : 0}">
                <div class="mb-3">
                    <label class="form-label small fw-semibold">Category Name</label>
                    <input type="text" name="name" class="form-control" required value="<c:out value='${editCategory.name}'/>">
                </div>
                <div class="mb-3">
                    <label class="form-label small fw-semibold">Description</label>
                    <textarea name="description" rows="2" class="form-control"><c:out value="${editCategory.description}"/></textarea>
                </div>
                <div class="mb-3">
                    <label class="form-label small fw-semibold">Category Icon</label>
                    <select name="imageUrl" class="form-select">
                        <option value="assets/images/foods/truffle-margherita-pizza.jpg">Pizza</option>
                        <option value="assets/images/foods/double-smash-classic-burger.jpg">Burger</option>
                        <option value="assets/images/foods/hyderabadi-dum-biryani.jpg">Indian</option>
                        <option value="assets/images/foods/spicy-miso-ramen-bowl.jpg">Asian</option>
                        <option value="assets/images/foods/mediterranean-quinoa-power-salad.jpg">Salad</option>
                        <option value="assets/images/foods/lotus-biscoff-thick-shake.jpg">Dessert</option>
                    </select>
                </div>
                <div class="mb-3">
                    <label class="form-label small fw-semibold">Display Order</label>
                    <input type="number" name="displayOrder" class="form-control" value="${editCategory != null ? editCategory.displayOrder : 1}">
                </div>
                <div class="form-check mb-3">
                    <input class="form-check-input" type="checkbox" name="active" id="catActive" ${editCategory == null || editCategory.active ? 'checked' : ''}>
                    <label class="form-check-label small" for="catActive">Active</label>
                </div>
                <button type="submit" class="fh-btn fh-btn-primary w-100">${editCategory != null ? 'Update Category' : 'Create Category'}</button>
            </form>
        </div>
    </div>

    <div class="col-lg-8">
        <div class="fh-card p-4">
            <h5 class="fw-bold mb-3">Existing Categories</h5>
            <div class="table-responsive">
                <table class="table align-middle mb-0">
                    <thead class="table-light">
                    <tr>
                        <th>Order</th>
                        <th>Name</th>
                        <th>Dishes</th>
                        <th>Status</th>
                        <th class="text-end">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="cat" items="${categories}">
                        <tr>
                            <td>${cat.displayOrder}</td>
                            <td class="fw-bold"><c:out value="${cat.name}"/></td>
                            <td>${cat.itemCount}</td>
                            <td><span class="fh-badge ${cat.active ? 'fh-badge-success' : 'fh-badge-danger'}">${cat.active ? 'Active' : 'Hidden'}</span></td>
                            <td class="text-end">
                                <a href="${pageContext.request.contextPath}/admin/categories?edit=${cat.id}" class="btn btn-sm btn-outline-dark rounded-3">Edit</a>
                                <form action="${pageContext.request.contextPath}/admin/categories" method="post" class="d-inline">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="${cat.id}">
                                    <button type="submit" class="btn btn-sm btn-outline-danger rounded-3" onclick="return confirm('Delete category?');">Delete</button>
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
