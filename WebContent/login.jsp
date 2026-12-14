<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Login / Register - SmartHire"/>
</jsp:include>

<div class="row justify-content-center g-4">
    <c:if test="${not empty error}">
        <div class="col-12">
            <div class="alert alert-danger">${error}</div>
        </div>
    </c:if>

    <!-- Login Card -->
    <div class="col-md-5">
        <div class="card border-0 shadow-sm h-100">
            <div class="card-header bg-white fw-bold">Sign In</div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/login">
                    <div class="mb-3">
                        <label class="form-label">Email</label>
                        <input type="email" name="email" class="form-control" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Password</label>
                        <input type="password" name="password" class="form-control" required>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Login</button>
                </form>
            </div>
        </div>
    </div>

    <!-- Register Card -->
    <div class="col-md-6">
        <div class="card border-0 shadow-sm h-100">
            <div class="card-header bg-white fw-bold">Create Account</div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/register">
                    <div class="row g-3">
                        <div class="col-md-6">
                            <label class="form-label">Full Name</label>
                            <input type="text" name="fullName" class="form-control" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Role</label>
                            <select name="role" class="form-select" required>
                                <option value="CANDIDATE">Candidate</option>
                                <option value="RECRUITER">Recruiter</option>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Email</label>
                            <input type="email" name="email" class="form-control" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Password</label>
                            <input type="password" name="password" class="form-control" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Skills (Candidates, comma-separated)</label>
                            <input type="text" name="skills" class="form-control" placeholder="Java, MySQL, Spring">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Company Name (Recruiters)</label>
                            <input type="text" name="companyName" class="form-control" placeholder="Acme Corp">
                        </div>
                        <div class="col-12">
                            <button type="submit" class="btn btn-success w-100">Register &amp; Continue</button>
                        </div>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
