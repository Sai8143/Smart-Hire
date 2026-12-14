<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="My Applications - SmartHire"/>
</jsp:include>

<h2 class="fw-bold mb-4">My Application Pipeline</h2>

<c:choose>
    <c:when test="${empty applications}">
        <div class="alert alert-info">You haven't applied to any jobs yet. <a href="${pageContext.request.contextPath}/jobs">Browse active jobs</a>.</div>
    </c:when>
    <c:otherwise>
        <div class="d-flex flex-column gap-4">
            <c:forEach var="app" items="${applications}">
                <c:set var="st" value="${app.status}"/>
                <c:set var="progressPct" value="${st == 'APPLIED' ? 12 : (st == 'VIEWED' ? 35 : (st == 'SHORTLISTED' ? 60 : (st == 'INTERVIEW_SCHEDULED' ? 82 : 100)))}"/>

                <div class="card border-0 shadow-sm reveal-card">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-start flex-wrap gap-2">
                            <div>
                                <h5 class="fw-bold mb-1">${app.jobTitle}</h5>
                                <div class="text-muted small">${app.companyName} &bull; Updated: ${app.statusUpdatedAt}</div>
                            </div>
                            <span class="badge ${st == 'REJECTED' ? 'bg-danger' : (st == 'HIRED' ? 'bg-success' : 'bg-primary')} fs-6">
                                ${st}
                            </span>
                        </div>

                        <!-- Animated Horizontal Step-Progress Tracker -->
                        <div class="pipeline-tracker">
                            <div class="pipeline-track-bg"></div>
                            <div class="pipeline-track-fill" data-progress="${progressPct}"></div>

                            <div class="pipeline-step ${st == 'APPLIED' ? 'active' : 'completed'}">
                                <div class="pipeline-node">1</div>
                                <div class="small">Applied</div>
                            </div>
                            <div class="pipeline-step ${st == 'VIEWED' ? 'active' : (st != 'APPLIED' ? 'completed' : '')}">
                                <div class="pipeline-node">2</div>
                                <div class="small">Viewed</div>
                            </div>
                            <div class="pipeline-step ${st == 'SHORTLISTED' ? 'active' : (st == 'INTERVIEW_SCHEDULED' || st == 'HIRED' || st == 'REJECTED' ? 'completed' : '')}">
                                <div class="pipeline-node">3</div>
                                <div class="small">Shortlisted</div>
                            </div>
                            <div class="pipeline-step ${st == 'INTERVIEW_SCHEDULED' ? 'active' : (st == 'HIRED' ? 'completed' : '')}">
                                <div class="pipeline-node">4</div>
                                <div class="small">Interview</div>
                            </div>
                            <div class="pipeline-step ${st == 'HIRED' ? 'completed' : (st == 'REJECTED' ? 'rejected' : '')}">
                                <div class="pipeline-node">${st == 'REJECTED' ? '✕' : '5'}</div>
                                <div class="small">${st == 'REJECTED' ? 'Closed' : 'Hired'}</div>
                            </div>
                        </div>

                        <!-- Lottie Milestone Feedback -->
                        <c:if test="${st == 'HIRED' || st == 'INTERVIEW_SCHEDULED'}">
                            <div class="d-flex align-items-center gap-3 bg-success-subtle rounded p-3 mt-2">
                                <lottie-player
                                    src="https://assets2.lottiefiles.com/packages/lf20_touohxv0.json"
                                    background="transparent" speed="1"
                                    style="width: 56px; height: 56px;" autoplay>
                                </lottie-player>
                                <div>
                                    <div class="fw-semibold text-success">
                                        ${st == 'HIRED' ? 'Congratulations! You have been hired!' : 'Interview Scheduled!'}
                                    </div>
                                    <div class="small text-muted">Check your email for next steps from ${app.companyName}.</div>
                                </div>
                            </div>
                        </c:if>

                        <c:if test="${st == 'REJECTED' && not empty app.rejectionReason}">
                            <div class="d-flex align-items-center gap-3 bg-danger-subtle rounded p-3 mt-2">
                                <lottie-player
                                    src="https://assets4.lottiefiles.com/packages/lf20_tl52xzvn.json"
                                    background="transparent" speed="1"
                                    style="width: 48px; height: 48px;" autoplay>
                                </lottie-player>
                                <div>
                                    <div class="fw-semibold text-danger">Application Feedback</div>
                                    <div class="small text-dark">Reason: <strong>${app.rejectionReason}</strong></div>
                                </div>
                            </div>
                        </c:if>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
