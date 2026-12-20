<% request.setAttribute("pageTitle", "Explore Menu | FoodieHub"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="container py-4">
    <!-- Menu Header -->
    <div class="fh-card p-4 p-md-5 mb-4 border-0" style="background: linear-gradient(120deg, #FAF2E8 0%, #FDF0E8 100%);">
        <div class="row align-items-center g-3">
            <div class="col-md-8">
                <span class="fh-badge fh-badge-primary mb-2">Freshly Cooked Menu</span>
                <h1 class="fw-bold mb-1">Explore Our Delicious Menu</h1>
                <p class="text-muted mb-0">
                    Showing <strong>${totalItems}</strong> freshly prepared dishes across artisanal cuisines.
                </p>
            </div>
            <div class="col-md-4 text-md-end">
                <a href="${pageContext.request.contextPath}/cart" class="fh-btn fh-btn-dark">
                    <i class="bi bi-bag-heart"></i> View Cart
                </a>
            </div>
        </div>
    </div>

    <!-- Filter & Search Bar -->
    <div class="fh-card p-3 p-md-4 mb-4">
        <form action="${pageContext.request.contextPath}/menu" method="get" class="row g-2 align-items-center">
            <div class="col-md-4">
                <div class="input-group">
                    <span class="input-group-text bg-white border-end-0"><i class="bi bi-search text-muted"></i></span>
                    <input type="text" name="q" class="form-control border-start-0" placeholder="Search dish or ingredient..."
                           value="<c:out value='${searchQuery}'/>">
                </div>
            </div>
            <div class="col-md-3">
                <select name="category" class="form-select">
                    <option value="">All Categories</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.id}" ${selectedCategory == cat.id ? 'selected' : ''}>
                            <c:out value="${cat.name}"/> (${cat.itemCount})
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2">
                <select name="diet" class="form-select">
                    <option value="">All Diets</option>
                    <option value="veg" ${selectedDiet == 'veg' ? 'selected' : ''}>Pure Veg Only</option>
                    <option value="nonveg" ${selectedDiet == 'nonveg' ? 'selected' : ''}>Non-Veg</option>
                </select>
            </div>
            <div class="col-md-2">
                <select name="sort" class="form-select">
                    <option value="popularity" ${selectedSort == 'popularity' ? 'selected' : ''}>Most Popular</option>
                    <option value="price_asc" ${selectedSort == 'price_asc' ? 'selected' : ''}>Price: Low to High</option>
                    <option value="price_desc" ${selectedSort == 'price_desc' ? 'selected' : ''}>Price: High to Low</option>
                    <option value="rating" ${selectedSort == 'rating' ? 'selected' : ''}>Highest Rated</option>
                </select>
            </div>
            <div class="col-md-1 d-grid">
                <button type="submit" class="fh-btn fh-btn-primary fh-btn-sm py-2">Filter</button>
            </div>
        </form>
    </div>

    <!-- Category Chips -->
    <div class="d-flex flex-wrap gap-2 mb-4">
        <a href="${pageContext.request.contextPath}/menu?diet=${selectedDiet}&sort=${selectedSort}"
           class="fh-btn fh-btn-sm rounded-pill ${selectedCategory == null ? 'fh-btn-dark' : 'fh-btn-outline'}">All Dishes</a>
        <c:forEach var="cat" items="${categories}">
            <a href="${pageContext.request.contextPath}/menu?category=${cat.id}&diet=${selectedDiet}&sort=${selectedSort}"
               class="fh-btn fh-btn-sm rounded-pill ${selectedCategory == cat.id ? 'fh-btn-dark' : 'fh-btn-outline'}">
                <c:out value="${cat.name}"/>
            </a>
        </c:forEach>
    </div>

    <!-- Menu Grid -->
    <c:choose>
        <c:when test="${empty foodItems}">
            <div class="fh-card p-5 text-center my-4">
                <div class="fh-benefit-icon mx-auto mb-3"><i class="bi bi-search"></i></div>
                <h4 class="fw-bold mb-2">No matching dishes found</h4>
                <p class="text-muted mb-4">We couldn't find any dishes matching your current search or filter criteria.</p>
                <a href="${pageContext.request.contextPath}/menu" class="fh-btn fh-btn-primary">Reset All Filters</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-4">
                <c:forEach var="dish" items="${foodItems}">
                    <%@ include file="/WEB-INF/views/common/food-card.jspf" %>
                </c:forEach>
            </div>

            <!-- Pagination -->
            <c:if test="${totalPages > 1}">
                <nav class="mt-5 d-flex justify-content-center" aria-label="Menu pagination">
                    <ul class="pagination">
                        <c:forEach begin="1" end="${totalPages}" var="p">
                            <c:url var="pageUrl" value="/menu">
                                <c:param name="page" value="${p}"/>
                                <c:if test="${selectedCategory != null}"><c:param name="category" value="${selectedCategory}"/></c:if>
                                <c:if test="${not empty searchQuery}"><c:param name="q" value="${searchQuery}"/></c:if>
                                <c:if test="${not empty selectedDiet}"><c:param name="diet" value="${selectedDiet}"/></c:if>
                                <c:if test="${not empty selectedSort}"><c:param name="sort" value="${selectedSort}"/></c:if>
                            </c:url>
                            <li class="page-item ${p == currentPage ? 'active' : ''}">
                                <a class="page-link" href="${pageUrl}">${p}</a>
                            </li>
                        </c:forEach>
                    </ul>
                </nav>
            </c:if>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
