<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Active Jobs - SmartHire"/>
</jsp:include>

<div class="d-flex flex-wrap justify-content-between align-items-center mb-4 gap-3">
    <div>
        <h2 class="fw-bold mb-1">Active Transparent Jobs</h2>
        <p class="text-muted mb-0">Verified active listings with upfront salary, work-mode, and weighted skill match.</p>
    </div>
    <form class="d-flex gap-2" method="get" action="${pageContext.request.contextPath}/jobs">
        <input type="text" name="q" value="${keyword}" class="form-control" placeholder="Search title, company, location...">
        <select name="workMode" class="form-select" style="width: 150px;">
            <option value="ALL" ${workMode == 'ALL' ? 'selected' : ''}>All Modes</option>
            <option value="REMOTE" ${workMode == 'REMOTE' ? 'selected' : ''}>Remote</option>
            <option value="HYBRID" ${workMode == 'HYBRID' ? 'selected' : ''}>Hybrid</option>
            <option value="ONSITE" ${workMode == 'ONSITE' ? 'selected' : ''}>Onsite</option>
        </select>
        <button type="submit" class="btn btn-primary">Filter</button>
    </form>
</div>

<c:choose>
    <c:when test="${empty jobs}">
        <div class="card border-0 shadow-sm text-center p-5">
            <lottie-player
                src="https://assets10.lottiefiles.com/packages/lf20_tmsiddoc.json"
                background="transparent" speed="1"
                style="width: 180px; height: 180px; margin: 0 auto;"
                loop autoplay>
            </lottie-player>
            <h4 class="fw-semibold mt-3">No Active Jobs Match Your Filter</h4>
            <p class="text-muted">Try clearing your search or checking back soon—expired ghost jobs are automatically hidden.</p>
            <div>
                <a href="${pageContext.request.contextPath}/jobs" class="btn btn-outline-primary btn-sm">Reset Filters</a>
            </div>
        </div>
    </c:when>
    <c:otherwise>
        <div class="row g-4">
            <c:forEach var="job" items="${jobs}" varStatus="loop">
                <div class="col-md-6">
                    <div class="card h-100 border-0 shadow-sm reveal-card">
                        <div class="card-body d-flex flex-column">
                            <div class="d-flex justify-content-between align-items-start mb-2">
                                <div>
                                    <h5 class="card-title fw-bold mb-1">${job.title}</h5>
                                    <div class="text-muted small">
                                        <i class="bi bi-building me-1"></i>${job.companyName} &bull;
                                        <i class="bi bi-geo-alt me-1"></i>${job.location}
                                    </div>
                                </div>
                                <c:if test="${job.recruiterActiveRecently}">
                                    <span class="badge bg-success-subtle text-success border border-success-subtle px-2 py-1">
                                        <span class="radar-dot"></span>Recruiter Active Recently
                                    </span>
                                </c:if>
                            </div>

                            <!-- Salary & Work-Mode Transparency -->
                            <div class="d-flex flex-wrap gap-2 my-2">
                                <span class="badge bg-primary-subtle text-primary border border-primary-subtle px-2 py-1">
                                    <i class="bi bi-currency-rupee"></i>${job.minSalary} LPA - &#8377;${job.maxSalary} LPA
                                </span>
                                <span class="badge bg-info-subtle text-dark border border-info-subtle px-2 py-1">
                                    <i class="bi bi-laptop me-1"></i>
                                    <c:choose>
                                        <c:when test="${job.workMode == 'HYBRID'}">
                                            Hybrid &bull; ${job.hybridDaysOffice} Days/Week Office
                                        </c:when>
                                        <c:otherwise>${job.workMode}</c:otherwise>
                                    </c:choose>
                                </span>
                            </div>

                            <p class="card-text text-secondary small mt-1">${job.description}</p>

                            <!-- Weighted Skill-Match Score Breakdown -->
                            <c:set var="pct" value="${job.skillMatch.matchPercentage}"/>
                            <c:set var="barColor" value="${pct >= 75 ? 'bg-success' : (pct >= 40 ? 'bg-warning' : 'bg-danger')}"/>
                            <div class="mt-auto pt-3 border-top">
                                <div class="d-flex justify-content-between align-items-center mb-1">
                                    <span class="small fw-semibold">Skill Match Score</span>
                                    <span id="matchCounter-${job.id}" class="small fw-bold">0%</span>
                                </div>
                                <div class="progress mb-2" style="height: 8px;">
                                    <div class="progress-bar ${barColor} match-progress-bar"
                                         role="progressbar"
                                         data-target-score="${pct}"
                                         data-counter-target="matchCounter-${job.id}">
                                    </div>
                                </div>
                                <div class="skill-badge-list d-flex flex-wrap gap-1 mt-2">
                                    <c:forEach var="ms" items="${job.skillMatch.matchedSkills}">
                                        <span class="badge bg-success text-white skill-badge-pop">
                                            <i class="bi bi-check2 me-1"></i>${ms}
                                        </span>
                                    </c:forEach>
                                    <c:forEach var="mis" items="${job.skillMatch.missingSkills}">
                                        <span class="badge bg-light text-secondary border skill-badge-pop">
                                            ${mis}
                                        </span>
                                    </c:forEach>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
