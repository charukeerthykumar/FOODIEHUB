<% request.setAttribute("pageTitle", "My Wishlist | FoodieHub"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<div class="container py-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
            <span class="fh-badge fh-badge-primary mb-1">Saved Dishes</span>
            <h1 class="fw-bold mb-0">My Wishlist</h1>
        </div>
        <a href="${pageContext.request.contextPath}/menu" class="fh-btn fh-btn-outline fh-btn-sm">
            <i class="bi bi-grid"></i> Browse Menu
        </a>
    </div>

    <c:choose>
        <c:when test="${empty favorites}">
            <div class="fh-card p-5 text-center mx-auto my-4" style="max-width: 560px;">
                <div class="fh-benefit-icon mx-auto mb-3" style="width:72px;height:72px;font-size:2rem;border-radius:22px;color:#DC2626;background:#FEF2F2;">
                    <i class="bi bi-heart"></i>
                </div>
                <h4 class="fw-bold mb-2">Your wishlist is empty</h4>
                <p class="text-muted mb-4">Tap the heart icon on any dish card to save your cravings for later.</p>
                <a href="${pageContext.request.contextPath}/menu" class="fh-btn fh-btn-primary px-4 py-3">Discover Dishes</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-4">
                <c:forEach var="dish" items="${favorites}">
                    <%@ include file="/WEB-INF/views/common/food-card.jspf" %>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
