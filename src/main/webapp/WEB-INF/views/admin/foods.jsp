<% request.setAttribute("adminTitle", "Manage Food Items"); request.setAttribute("activeAdminNav", "foods"); %>
<%@ include file="/WEB-INF/views/common/admin-sidebar.jspf" %>

<h2 class="fw-bold mb-4">Food Menu Management</h2>

<div class="fh-card p-4 mb-4">
    <h5 class="fw-bold mb-3">${editFood != null ? 'Edit Dish' : 'Add New Dish'}</h5>
    <form action="${pageContext.request.contextPath}/admin/foods" method="post" enctype="multipart/form-data" class="row g-3">
        <input type="hidden" name="action" value="save">
        <input type="hidden" name="id" value="${editFood != null ? editFood.id : 0}">

        <div class="col-md-4">
            <label class="form-label small fw-semibold">Dish Name</label>
            <input type="text" name="name" class="form-control" required value="<c:out value='${editFood.name}'/>">
        </div>
        <div class="col-md-3">
            <label class="form-label small fw-semibold">Category</label>
            <select name="categoryId" class="form-select" required>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.id}" ${editFood != null && editFood.categoryId == cat.id ? 'selected' : ''}>
                        <c:out value="${cat.name}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-2">
            <label class="form-label small fw-semibold">Price (Rs.)</label>
            <input type="number" step="0.01" min="1" name="price" class="form-control" required value="${editFood.price}">
        </div>
        <div class="col-md-3">
            <label class="form-label small fw-semibold">Original Price (Optional)</label>
            <input type="number" step="0.01" min="1" name="originalPrice" class="form-control" value="${editFood.originalPrice}">
        </div>

        <div class="col-md-6">
            <label class="form-label small fw-semibold">Description</label>
            <textarea name="description" rows="2" class="form-control" required><c:out value="${editFood.description}"/></textarea>
        </div>
        <div class="col-md-3">
            <label class="form-label small fw-semibold">Preset Image Path</label>
            <select name="imageUrl" class="form-select">
                <option value="assets/images/foods/truffle-margherita-pizza.jpg" ${editFood.imageUrl == 'assets/images/foods/truffle-margherita-pizza.jpg' || editFood.imageUrl == 'assets/images/food/pizza.svg' ? 'selected' : ''}>Artisan Pizza</option>
                <option value="assets/images/foods/double-smash-classic-burger.jpg" ${editFood.imageUrl == 'assets/images/foods/double-smash-classic-burger.jpg' || editFood.imageUrl == 'assets/images/food/burger.svg' ? 'selected' : ''}>Gourmet Burger</option>
                <option value="assets/images/foods/dal-makhani-garlic-naan.jpg" ${editFood.imageUrl == 'assets/images/foods/dal-makhani-garlic-naan.jpg' || editFood.imageUrl == 'assets/images/food/indian.svg' ? 'selected' : ''}>Indian Classic</option>
                <option value="assets/images/foods/spicy-miso-ramen-bowl.jpg" ${editFood.imageUrl == 'assets/images/foods/spicy-miso-ramen-bowl.jpg' || editFood.imageUrl == 'assets/images/food/asian.svg' ? 'selected' : ''}>Asian Bowl</option>
                <option value="assets/images/foods/mediterranean-quinoa-power-salad.jpg" ${editFood.imageUrl == 'assets/images/foods/mediterranean-quinoa-power-salad.jpg' || editFood.imageUrl == 'assets/images/food/salad.svg' ? 'selected' : ''}>Healthy Salad</option>
                <option value="assets/images/foods/belgian-chocolate-lava-cake.jpg" ${editFood.imageUrl == 'assets/images/foods/belgian-chocolate-lava-cake.jpg' || editFood.imageUrl == 'assets/images/food/dessert.svg' ? 'selected' : ''}>Dessert &amp; Shake</option>
            </select>
        </div>
        <div class="col-md-3">
            <label class="form-label small fw-semibold">Or Upload Image</label>
            <input type="file" name="imageFile" class="form-control" accept=".png,.jpg,.jpeg,.webp,.svg">
        </div>

        <div class="col-md-2">
            <label class="form-label small fw-semibold">Prep Time (mins)</label>
            <input type="number" name="prepTimeMins" class="form-control" value="${editFood != null ? editFood.prepTimeMins : 20}">
        </div>
        <div class="col-md-2">
            <label class="form-label small fw-semibold">Calories (kcal)</label>
            <input type="number" name="calories" class="form-control" value="${editFood.calories}">
        </div>
        <div class="col-md-8 d-flex flex-wrap align-items-end gap-4 pb-1">
            <div class="form-check">
                <input class="form-check-input" type="checkbox" name="veg" id="fVeg" ${editFood == null || editFood.veg ? 'checked' : ''}>
                <label class="form-check-label small fw-semibold" for="fVeg">Vegetarian</label>
            </div>
            <div class="form-check">
                <input class="form-check-input" type="checkbox" name="available" id="fAvail" ${editFood == null || editFood.available ? 'checked' : ''}>
                <label class="form-check-label small fw-semibold" for="fAvail">Available</label>
            </div>
            <div class="form-check">
                <input class="form-check-input" type="checkbox" name="featured" id="fFeat" ${editFood.featured ? 'checked' : ''}>
                <label class="form-check-label small fw-semibold" for="fFeat">Featured</label>
            </div>
            <div class="form-check">
                <input class="form-check-input" type="checkbox" name="bestseller" id="fBest" ${editFood.bestseller ? 'checked' : ''}>
                <label class="form-check-label small fw-semibold" for="fBest">Bestseller</label>
            </div>
            <button type="submit" class="fh-btn fh-btn-primary ms-auto">
                ${editFood != null ? 'Update Dish' : 'Add Dish'}
            </button>
            <c:if test="${editFood != null}">
                <a href="${pageContext.request.contextPath}/admin/foods" class="fh-btn fh-btn-outline">Cancel</a>
            </c:if>
        </div>
    </form>
</div>

<div class="fh-card p-4">
    <h5 class="fw-bold mb-3">All Menu Items (${foods.size()})</h5>
    <div class="table-responsive">
        <table class="table align-middle mb-0">
            <thead class="table-light">
            <tr>
                <th>Dish</th>
                <th>Category</th>
                <th>Diet</th>
                <th>Price</th>
                <th>Status</th>
                <th>Orders</th>
                <th class="text-end">Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="f" items="${foods}">
                <c:choose>
                    <c:when test="${f.imageUrl.startsWith('assets/uploads/') || f.imageUrl.startsWith('assets/images/foods/')}">
                        <c:set var="adminFoodImg" value="${f.imageUrl}"/>
                    </c:when>
                    <c:otherwise>
                        <c:set var="adminFoodImg" value="assets/images/foods/${f.slug}.jpg"/>
                    </c:otherwise>
                </c:choose>
                <tr>
                    <td>
                        <div class="d-flex align-items-center gap-2">
                            <img src="${pageContext.request.contextPath}/${adminFoodImg}"
                                 onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/${f.imageUrl}';"
                                 style="width:52px;height:42px;object-fit:cover;border-radius:10px;border:1px solid var(--fh-border);">
                            <div>
                                <div class="fw-bold"><c:out value="${f.name}"/></div>
                                <small class="text-muted">${f.featured ? 'Featured ' : ''}${f.bestseller ? '• Bestseller' : ''}</small>
                            </div>
                        </div>
                    </td>
                    <td><c:out value="${f.categoryName}"/></td>
                    <td><span class="fh-diet-dot ${f.veg ? '' : 'nonveg'}"></span></td>
                    <td class="fw-bold">Rs. <fmt:formatNumber value="${f.price}" maxFractionDigits="0"/></td>
                    <td>
                        <span class="fh-badge ${f.available ? 'fh-badge-success' : 'fh-badge-danger'}">
                            ${f.available ? 'Available' : 'Unavailable'}
                        </span>
                    </td>
                    <td>${f.orderCount}</td>
                    <td class="text-end">
                        <a href="${pageContext.request.contextPath}/admin/foods?edit=${f.id}" class="btn btn-sm btn-outline-dark rounded-3">Edit</a>
                        <form action="${pageContext.request.contextPath}/admin/foods" method="post" class="d-inline">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${f.id}">
                            <button type="submit" class="btn btn-sm btn-outline-danger rounded-3" onclick="return confirm('Delete this dish?');">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/admin-footer.jspf" %>
