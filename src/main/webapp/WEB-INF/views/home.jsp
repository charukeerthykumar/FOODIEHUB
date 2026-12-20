<% request.setAttribute("pageTitle", "FoodieHub - Good Food. Great Mood. Delivered."); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<c:if test="${not empty dbError}">
    <div class="container mt-3">
        <div class="alert alert-warning rounded-4 border-0 shadow-sm">
            <strong>Database Notice:</strong> <c:out value="${dbError}"/>
            <div class="small mt-1">Run <code>database/foodiehub.sql</code> in MySQL and check <code>src/main/resources/db.properties</code>.</div>
        </div>
    </div>
</c:if>

<!-- Hero Section -->
<section class="fh-hero">
    <div class="container">
        <div class="row align-items-center g-5">
            <div class="col-lg-6">
                <span class="fh-badge fh-badge-primary mb-3">
                    <i class="bi bi-stars"></i> Handcrafted Fresh Daily &bull; Express Delivery
                </span>
                <h1 class="fh-hero-title mb-3">
                    Good food. Great mood. <span>Delivered.</span>
                </h1>
                <p class="lead text-muted mb-4" style="max-width: 520px;">
                    From wood-fired sourdough pizzas and saffron dum biryanis to smash burgers and warm molten desserts &mdash; cooked fresh to order and brought hot to your table.
                </p>

                <form action="${pageContext.request.contextPath}/menu" method="get" class="mb-4">
                    <div class="input-group input-group-lg shadow-sm rounded-4 overflow-hidden bg-white border" style="border-color: var(--fh-border) !important;">
                        <span class="input-group-text bg-white border-0 ps-4 text-muted"><i class="bi bi-search"></i></span>
                        <input type="text" name="q" class="form-control border-0 px-2"
                               placeholder="Search pizza, biryani, burger, ramen...">
                        <button class="btn fh-btn-primary px-4 rounded-0" type="submit">
                            Explore Menu
                        </button>
                    </div>
                </form>

                <div class="d-flex flex-wrap align-items-center gap-3">
                    <a href="${pageContext.request.contextPath}/menu" class="fh-btn fh-btn-primary px-4 py-3">
                        <i class="bi bi-grid-fill"></i> Explore Full Menu
                    </a>
                    <c:choose>
                        <c:when test="${not empty sessionScope.sessionCustomer}">
                            <a href="${pageContext.request.contextPath}/orders" class="fh-btn fh-btn-outline px-4 py-3">
                                <i class="bi bi-clock-history"></i> Track My Orders
                            </a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/menu?sort=popularity" class="fh-btn fh-btn-outline px-4 py-3">
                                <i class="bi bi-fire text-primary"></i> Top Bestsellers
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <div class="col-lg-6">
                <div class="fh-hero-media">
                    <img src="${pageContext.request.contextPath}/assets/images/hero-feast.jpg"
                         onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/hero-feast.svg';"
                         alt="FoodieHub gourmet spread of pizza, biryani, and burger"
                         class="fh-hero-photo">
                    <div class="fh-hero-float top-left">
                        <span class="fh-badge fh-badge-success p-2 rounded-circle"><i class="bi bi-check2 fs-6"></i></span>
                        <div>
                            <div class="fw-bold small">Freshly Prepared</div>
                            <div class="text-muted" style="font-size: 0.74rem;">Made to order in 15&ndash;25 mins</div>
                        </div>
                    </div>
                    <div class="fh-hero-float bottom-right">
                        <span class="fh-badge fh-badge-warning p-2 rounded-circle"><i class="bi bi-star-fill"></i></span>
                        <div>
                            <div class="fw-bold small">Kitchen Favorites</div>
                            <div class="text-muted" style="font-size: 0.74rem;">Curated 6-cuisine menu</div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</section>

<!-- Popular Categories -->
<section class="container py-5">
    <div class="d-flex flex-wrap justify-content-between align-items-end gap-2 mb-4">
        <div>
            <span class="text-uppercase small fw-bold text-primary">Browse By Craving</span>
            <h2 class="fw-bold mb-0">Popular Categories</h2>
        </div>
        <a href="${pageContext.request.contextPath}/menu" class="fw-semibold text-primary">View All Dishes &rarr;</a>
    </div>
    <div class="row g-3">
        <c:forEach var="cat" items="${categories}">
            <c:set var="catPhoto" value="${cat.imageUrl}"/>
            <c:choose>
                <c:when test="${cat.slug == 'artisan-pizzas'}"><c:set var="catPhoto" value="assets/images/foods/truffle-margherita-pizza.jpg"/></c:when>
                <c:when test="${cat.slug == 'gourmet-burgers'}"><c:set var="catPhoto" value="assets/images/foods/double-smash-classic-burger.jpg"/></c:when>
                <c:when test="${cat.slug == 'indian-classics'}"><c:set var="catPhoto" value="assets/images/foods/hyderabadi-dum-biryani.jpg"/></c:when>
                <c:when test="${cat.slug == 'asian-bowls'}"><c:set var="catPhoto" value="assets/images/foods/spicy-miso-ramen-bowl.jpg"/></c:when>
                <c:when test="${cat.slug == 'healthy-salads'}"><c:set var="catPhoto" value="assets/images/foods/mediterranean-quinoa-power-salad.jpg"/></c:when>
                <c:when test="${cat.slug == 'desserts-shakes'}"><c:set var="catPhoto" value="assets/images/foods/lotus-biscoff-thick-shake.jpg"/></c:when>
            </c:choose>
            <div class="col-6 col-md-4 col-lg-2">
                <a href="${pageContext.request.contextPath}/menu?category=${cat.id}" class="d-block fh-card fh-cat-card h-100">
                    <div class="fh-cat-thumb">
                        <img src="${pageContext.request.contextPath}/${catPhoto}"
                             onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/${cat.imageUrl}';"
                             alt="<c:out value='${cat.name}'/>" loading="lazy">
                    </div>
                    <div class="fw-bold small text-dark"><c:out value="${cat.name}"/></div>
                    <small class="text-muted">${cat.itemCount} dishes</small>
                </a>
            </div>
        </c:forEach>
    </div>
</section>

<!-- Active Offers Banner (strictly DB-backed coupons) -->
<c:if test="${not empty offers}">
    <section class="container pb-4">
        <div class="fh-card p-4 p-md-5 text-white border-0"
             style="background: linear-gradient(125deg, #292522 0%, #5C2816 55%, #C95B2B 100%);">
            <div class="row align-items-center g-4">
                <div class="col-lg-5">
                    <span class="fh-badge fh-badge-warning mb-2"><i class="bi bi-ticket-perforated-fill"></i> ACTIVE COUPONS</span>
                    <h3 class="fw-bold text-white mb-2">Save More on Every Order</h3>
                    <p class="small mb-0" style="color: #F5E6DC;">
                        Redeem these verified promo codes directly in your FoodieHub cart before checkout.
                    </p>
                </div>
                <div class="col-lg-7">
                    <div class="row g-3">
                        <c:forEach var="offer" items="${offers}" end="2">
                            <div class="col-md-4">
                                <div class="p-3 rounded-4 h-100" style="background: rgba(255,255,255,0.12); border: 1px dashed rgba(255,255,255,0.38);">
                                    <div class="d-flex justify-content-between align-items-center mb-1">
                                        <span class="fw-bold text-warning"><c:out value="${offer.code}"/></span>
                                        <i class="bi bi-tag-fill text-warning small"></i>
                                    </div>
                                    <div class="small" style="color: #FFF3EB;"><c:out value="${offer.description}"/></div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </div>
        </div>
    </section>
</c:if>

<!-- Featured Dishes -->
<section class="container py-5">
    <div class="d-flex flex-wrap justify-content-between align-items-end gap-2 mb-4">
        <div>
            <span class="text-uppercase small fw-bold text-primary">Chef's Selection</span>
            <h2 class="fw-bold mb-0">Featured Dishes</h2>
        </div>
        <a href="${pageContext.request.contextPath}/menu" class="fw-semibold text-primary">Explore Full Menu &rarr;</a>
    </div>
    <div class="row g-4">
        <c:forEach var="dish" items="${featuredDishes}">
            <%@ include file="/WEB-INF/views/common/food-card.jspf" %>
        </c:forEach>
    </div>
</section>

<!-- Best Sellers -->
<section class="py-5 border-top border-bottom" style="background: var(--fh-bg-warm); border-color: var(--fh-border) !important;">
    <div class="container">
        <div class="d-flex flex-wrap justify-content-between align-items-end gap-2 mb-4">
            <div>
                <span class="text-uppercase small fw-bold text-danger">Most Ordered</span>
                <h2 class="fw-bold mb-0">Crowd-Favorite Best Sellers</h2>
            </div>
            <a href="${pageContext.request.contextPath}/menu?sort=popularity" class="fw-semibold text-primary">See Top Rated &rarr;</a>
        </div>
        <div class="row g-4">
            <c:forEach var="dish" items="${bestSellers}">
                <%@ include file="/WEB-INF/views/common/food-card.jspf" %>
            </c:forEach>
        </div>
    </div>
</section>

<!-- Why FoodieHub -->
<section class="container py-5">
    <div class="text-center mb-4">
        <span class="text-uppercase small fw-bold text-primary">The FoodieHub Standard</span>
        <h2 class="fw-bold mb-1">Why Order With FoodieHub?</h2>
        <p class="text-muted small mb-0">Thoughtful ingredients, effortless ordering, and transparent delivery from kitchen to door.</p>
    </div>
    <div class="row g-4">
        <div class="col-sm-6 col-lg-3">
            <div class="fh-card p-4 h-100">
                <div class="fh-benefit-icon"><i class="bi bi-leaf"></i></div>
                <h5 class="fw-bold mb-2">Freshly Prepared</h5>
                <p class="small text-muted mb-0">Every pizza, biryani, and bowl is cooked fresh on order with clearly marked veg &amp; non-veg preparation.</p>
            </div>
        </div>
        <div class="col-sm-6 col-lg-3">
            <div class="fh-card p-4 h-100">
                <div class="fh-benefit-icon"><i class="bi bi-bag-check"></i></div>
                <h5 class="fw-bold mb-2">Easy Ordering</h5>
                <p class="small text-muted mb-0">Filter by cuisine, diet, or price, save favorites to your wishlist, and reorder past meals in one tap.</p>
            </div>
        </div>
        <div class="col-sm-6 col-lg-3">
            <div class="fh-card p-4 h-100">
                <div class="fh-benefit-icon"><i class="bi bi-tag"></i></div>
                <h5 class="fw-bold mb-2">Transparent Savings</h5>
                <p class="small text-muted mb-0">Apply verified coupon codes in your cart with instant server-checked discounts and free delivery above Rs. 499.</p>
            </div>
        </div>
        <div class="col-sm-6 col-lg-3">
            <div class="fh-card p-4 h-100">
                <div class="fh-benefit-icon"><i class="bi bi-clock-history"></i></div>
                <h5 class="fw-bold mb-2">Reliable Service</h5>
                <p class="small text-muted mb-0">Track every stage from Placed and Preparing to Out for Delivery with saved delivery addresses.</p>
            </div>
        </div>
    </div>
</section>

<!-- Customer Testimonials -->
<c:if test="${not empty testimonials}">
    <section class="container pb-5">
        <div class="text-center mb-4">
            <span class="text-uppercase small fw-bold text-primary">Verified Reviews</span>
            <h2 class="fw-bold">Loved by Our Customers</h2>
        </div>
        <div class="row g-4">
            <c:forEach var="rev" items="${testimonials}">
                <div class="col-md-4">
                    <div class="fh-card p-4 h-100 d-flex flex-column justify-content-between">
                        <div>
                            <div class="text-warning mb-2 fs-6">
                                <c:forEach begin="1" end="${rev.rating}">&#9733;</c:forEach>
                            </div>
                            <p class="text-muted mb-3">&ldquo;<c:out value="${rev.comment}"/>&rdquo;</p>
                        </div>
                        <div class="pt-3 border-top" style="border-color: var(--fh-border) !important;">
                            <div class="fw-bold small"><c:out value="${rev.customerName}"/></div>
                            <small class="text-muted">Ordered <c:out value="${rev.foodItemName}"/></small>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </section>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
