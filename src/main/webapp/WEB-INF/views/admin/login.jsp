<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Login | FoodieHub</title>
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@600;700;800&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body class="fh-body" style="background: linear-gradient(135deg, #292522 0%, #4A2B1D 100%); min-height: 100vh;">
<div class="container py-5">
    <div class="row justify-content-center align-items-center" style="min-height: 82vh;">
        <div class="col-md-6 col-lg-4">
            <div class="fh-card p-4 p-md-5 border-0">
                <div class="text-center mb-4">
                    <span class="fh-brand-icon mb-2"><i class="bi bi-fire"></i></span>
                    <h3 class="fw-bold mb-1">FoodieHub Admin</h3>
                    <p class="text-muted small mb-0">Role-Protected Restaurant Management Portal</p>
                </div>

                <c:if test="${param.error == 'unauthorized'}">
                    <div class="alert alert-warning rounded-3 small">Please sign in with administrator credentials.</div>
                </c:if>
                <c:if test="${param.loggedOut == '1'}">
                    <div class="alert alert-success rounded-3 small">Admin session terminated safely.</div>
                </c:if>
                <c:if test="${not empty error}">
                    <div class="alert alert-danger rounded-3 small"><c:out value="${error}"/></div>
                </c:if>

                <form action="${pageContext.request.contextPath}/admin/login" method="post">
                    <div class="mb-3">
                        <label class="form-label fw-semibold small">Admin Username or Email</label>
                        <div class="input-group">
                            <span class="input-group-text bg-white"><i class="bi bi-person-badge text-muted"></i></span>
                            <input type="text" name="username" class="form-control" required placeholder="admin">
                        </div>
                    </div>
                    <div class="mb-4">
                        <label class="form-label fw-semibold small">Password</label>
                        <div class="input-group">
                            <span class="input-group-text bg-white"><i class="bi bi-lock text-muted"></i></span>
                            <input type="password" id="adminPw" name="password" class="form-control" required placeholder="Enter admin password">
                            <button class="btn btn-outline-secondary fh-pw-toggle" type="button" data-target="adminPw" aria-label="Show password">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                    </div>
                    <button type="submit" class="fh-btn fh-btn-primary w-100 py-2">Sign In to Dashboard</button>
                </form>

                <div class="p-3 rounded-3 border bg-light small mt-4 mb-3">
                    <strong>Demo Admin Account:</strong><br>
                    Username: <code>admin</code> &bull; Password: <code>Admin@123</code>
                </div>

                <div class="text-center">
                    <a href="${pageContext.request.contextPath}/home" class="small text-muted">&larr; Back to Customer Storefront</a>
                </div>
            </div>
        </div>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
