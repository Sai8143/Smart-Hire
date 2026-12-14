<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${param.pageTitle != null ? param.pageTitle : 'Smart Recruitment Platform'}</title>
    <!-- Bootstrap 5.3 CSS & Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <!-- Shared Motion Effects -->
    <link href="${pageContext.request.contextPath}/assets/css/motion-effects.css" rel="stylesheet">
</head>
<body class="bg-light d-flex flex-column min-vh-100">
<nav class="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/jobs">
            <i class="bi bi-briefcase-fill text-primary me-2"></i>SmartHire
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="mainNav">
            <ul class="navbar-nav me-auto">
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/jobs">Active Jobs</a>
                </li>
                <c:if test="${sessionScope.user != null && sessionScope.user.role == 'CANDIDATE'}">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/candidate/dashboard">My Applications</a>
                    </li>
                </c:if>
                <c:if test="${sessionScope.user != null && sessionScope.user.role == 'RECRUITER'}">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/recruiter/dashboard">Recruiter Dashboard</a>
                    </li>
                </c:if>
            </ul>
            <div class="d-flex align-items-center gap-2">
                <c:choose>
                    <c:when test="${sessionScope.user != null}">
                        <span class="text-light small me-2">
                            <i class="bi bi-person-circle me-1"></i>${sessionScope.user.fullName}
                            <span class="badge bg-secondary ms-1">${sessionScope.user.role}</span>
                        </span>
                        <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-light btn-sm">Logout</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/login.jsp" class="btn btn-outline-light btn-sm">Login</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</nav>
<main class="container my-4 flex-grow-1">
