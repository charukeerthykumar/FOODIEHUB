<% request.setAttribute("pageTitle", "Dish Details | FoodieHub"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:choose>
    <c:when test="${food.imageUrl.startsWith('assets/uploads/') || food.imageUrl.startsWith('assets/images/foods/')}">
        <c:set var="resolvedDetailImg" value="${food.imageUrl}"/>
    </c:when>
    <c:otherwise>
        <c:set var="resolvedDetailImg" value="assets/images/foods/${food.slug}.jpg"/>
    </c:otherwise>
</c:choose>

<div class="container py-4">
    <nav aria-label="breadcrumb" class="mb-3">
        <ol class="breadcrumb small">
            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Home</a></li>
            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/menu?category=${food.categoryId}"><c:out value="${food.categoryName}"/></a></li>
            <li class="breadcrumb-item active"><c:out value="${food.name}"/></li>
        </ol>
    </nav>

    <div class="fh-card p-4 p-md-5 mb-5">
        <div class="row g-4 g-lg-5 align-items-center">
            <div class="col-lg-5">
                <div class="rounded-4 overflow-hidden bg-light position-relative shadow-sm">
                    <img src="${pageContext.request.contextPath}/${resolvedDetailImg}"
                         onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/${food.imageUrl}';"
                         alt="<c:out value='${food.name}'/>" class="img-fluid w-100" style="height: 360px; object-fit: cover;">
                    <button type="button"
                            class="fh-fav-btn ${food.favorited ? 'active' : ''}"
                            data-food-id="${food.id}"
                            data-url="${pageContext.request.contextPath}/favorites"
                            aria-label="Toggle Wishlist">
                        <c:choose>
                            <c:when test="${food.favorited}">&#10084;</c:when>
                            <c:otherwise>&#9825;</c:otherwise>
                        </c:choose>
                    </button>
                </div>
            </div>
            <div class="col-lg-7">
                <div class="d-flex flex-wrap align-items-center gap-2 mb-2">
                    <span class="fh-diet-dot ${food.veg ? '' : 'nonveg'}"></span>
                    <span class="fw-semibold small text-muted">${food.veg ? 'Pure Vegetarian' : 'Non-Vegetarian'}</span>
                    <span class="fh-badge fh-badge-primary"><c:out value="${food.categoryName}"/></span>
                    <c:if test="${food.bestseller}">
                        <span class="fh-badge fh-badge-dark"><i class="bi bi-fire text-warning"></i> Bestseller</span>
                    </c:if>
                </div>

                <h1 class="fw-bold mb-2"><c:out value="${food.name}"/></h1>
                <div class="d-flex flex-wrap align-items-center gap-3 mb-3">
                    <span class="fh-badge fh-badge-success fs-6">
                        &#9733; <fmt:formatNumber value="${food.ratingAvg}" minFractionDigits="1" maxFractionDigits="1"/>
                    </span>
                    <span class="text-muted small">${food.reviewCount} reviews &bull; ${food.orderCount}+ orders</span>
                    <span class="text-muted small"><i class="bi bi-clock text-primary"></i> ~${food.prepTimeMins} mins</span>
                    <c:if test="${food.calories != null}">
                        <span class="text-muted small"><i class="bi bi-fire text-danger"></i> ${food.calories} kcal</span>
                    </c:if>
                </div>

                <p class="text-muted fs-6 mb-4"><c:out value="${food.description}"/></p>

                <div class="d-flex align-items-baseline gap-3 mb-4">
                    <span class="display-6 fw-bold text-dark">Rs. <fmt:formatNumber value="${food.price}" maxFractionDigits="0"/></span>
                    <c:if test="${food.originalPrice != null && food.originalPrice > food.price}">
                        <span class="fs-5 text-muted text-decoration-line-through">
                            Rs. <fmt:formatNumber value="${food.originalPrice}" maxFractionDigits="0"/>
                        </span>
                        <span class="fh-badge fh-badge-warning">${food.discountPercentage}% OFF</span>
                    </c:if>
                </div>

                <c:choose>
                    <c:when test="${food.available}">
                        <form class="fh-ajax-cart-form d-flex flex-wrap align-items-center gap-3"
                              action="${pageContext.request.contextPath}/cart" method="post">
                            <input type="hidden" name="action" value="add">
                            <input type="hidden" name="foodId" value="${food.id}">
                            <div class="input-group" style="width: 135px;">
                                <span class="input-group-text bg-white">Qty</span>
                                <input type="number" name="quantity" value="1" min="1" max="10" class="form-control">
                            </div>
                            <button type="submit" class="fh-btn fh-btn-primary px-4 py-2">
                                <i class="bi bi-bag-plus"></i> Add to Cart
                            </button>
                            <a href="${pageContext.request.contextPath}/cart" class="fh-btn fh-btn-outline py-2">Go to Cart</a>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <div class="alert alert-danger d-inline-block rounded-4 mb-0">Currently Out of Stock</div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <!-- Reviews Section -->
    <div class="row g-4">
        <div class="col-lg-7">
            <h3 class="fw-bold mb-3">Customer Reviews (${reviews.size()})</h3>
            <c:choose>
                <c:when test="${empty reviews}">
                    <div class="fh-card p-4 text-muted">No reviews yet. Be the first to taste and share your feedback!</div>
                </c:when>
                <c:otherwise>
                    <div class="d-grid gap-3">
                        <c:forEach var="rev" items="${reviews}">
                            <div class="fh-card p-4">
                                <div class="d-flex justify-content-between align-items-center">
                                    <strong><c:out value="${rev.customerName}"/></strong>
                                    <span class="text-warning">
                                        <c:forEach begin="1" end="${rev.rating}">&#9733;</c:forEach>
                                    </span>
                                </div>
                                <p class="text-muted mb-2 mt-2"><c:out value="${rev.comment}"/></p>
                                <small class="text-muted"><fmt:formatDate value="${rev.createdAt}" pattern="dd MMM yyyy"/></small>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <div class="col-lg-5">
            <div class="fh-card p-4">
                <h4 class="fw-bold mb-3">Write a Review</h4>
                <c:choose>
                    <c:when test="${not empty sessionScope.sessionCustomer}">
                        <form action="${pageContext.request.contextPath}/review" method="post">
                            <input type="hidden" name="foodId" value="${food.id}">
                            <div class="mb-3">
                                <label class="form-label fw-semibold small">Rating</label>
                                <select name="rating" class="form-select" required>
                                    <option value="5">5 - Extraordinary</option>
                                    <option value="4">4 - Very Good</option>
                                    <option value="3">3 - Good</option>
                                    <option value="2">2 - Fair</option>
                                    <option value="1">1 - Needs Improvement</option>
                                </select>
                            </div>
                            <div class="mb-3">
                                <label class="form-label fw-semibold small">Your Feedback</label>
                                <textarea name="comment" rows="3" class="form-control" required maxlength="500"
                                          placeholder="Share taste, freshness, and portion details..."></textarea>
                            </div>
                            <button type="submit" class="fh-btn fh-btn-dark w-100">Submit Review</button>
                        </form>
                    </c:when>
                    <c:otherwise>
                        <p class="text-muted mb-3">Please sign in to post a verified review.</p>
                        <a href="${pageContext.request.contextPath}/login" class="fh-btn fh-btn-primary w-100">Login to Review</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
