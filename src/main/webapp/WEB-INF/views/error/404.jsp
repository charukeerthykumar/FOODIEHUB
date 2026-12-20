<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<% request.setAttribute("pageTitle", "404 - Page Not Found | FoodieHub"); %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container py-5 text-center">
    <div class="fh-card p-5 mx-auto" style="max-width: 540px;">
        <h1 class="display-3 fw-bold text-warning">404</h1>
        <h3 class="fw-bold mb-2">Plate Not Found</h3>
        <p class="text-muted mb-4">The page you requested doesn't exist or may have moved.</p>
        <a href="${pageContext.request.contextPath}/home" class="fh-btn fh-btn-primary">Back to Home</a>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
