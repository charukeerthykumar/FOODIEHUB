<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container py-5 text-center">
    <div class="fh-card p-5 mx-auto" style="max-width: 600px;">
        <h1 class="display-4 fw-bold text-danger">500</h1>
        <h3 class="fw-bold mb-2">Kitchen Encountered a Hiccup</h3>
        <p class="text-muted mb-3">An unexpected server error occurred. Please try again or verify your database connection.</p>
        <a href="${pageContext.request.contextPath}/home" class="fh-btn fh-btn-primary mt-2">Return Home</a>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
