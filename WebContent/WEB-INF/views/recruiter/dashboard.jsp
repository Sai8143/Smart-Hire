<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/views/common/header.jsp">
    <jsp:param name="pageTitle" value="Recruiter Dashboard - SmartHire"/>
</jsp:include>

<h2 class="fw-bold mb-4">Recruiter Dashboard</h2>

<c:if test="${not empty error}">
    <div class="alert alert-danger">${error}</div>
</c:if>

<!-- Post New Job Card -->
<div class="card border-0 shadow-sm mb-4">
    <div class="card-header bg-white fw-bold">Post a Transparent Job</div>
    <div class="card-body">
        <form id="postJobForm" method="post" action="${pageContext.request.contextPath}/recruiter/post-job" novalidate>
            <div class="row g-3">
                <div class="col-md-4">
                    <label class="form-label">Job Title</label>
                    <input type="text" name="title" class="form-control" required>
                </div>
                <div class="col-md-4">
                    <label class="form-label">Company Name</label>
                    <input type="text" name="companyName" class="form-control" required>
                </div>
                <div class="col-md-4">
                    <label class="form-label">Location</label>
                    <input type="text" name="location" class="form-control" required>
                </div>
                <div class="col-md-3">
                    <label class="form-label">Min Salary (LPA)</label>
                    <input type="number" step="0.1" min="0.1" id="minSalary" name="minSalary" class="form-control" required>
                </div>
                <div class="col-md-3">
                    <label class="form-label">Max Salary (LPA)</label>
                    <input type="number" step="0.1" min="0.1" id="maxSalary" name="maxSalary" class="form-control" required>
                </div>
                <div class="col-md-3">
                    <label class="form-label">Work Mode</label>
                    <select id="workModeSelect" name="workMode" class="form-select" required>
                        <option value="REMOTE">Remote</option>
                        <option value="HYBRID">Hybrid</option>
                        <option value="ONSITE">Onsite</option>
                    </select>
                </div>
                <div class="col-md-3">
                    <div id="hybridDaysGroup" class="slide-expand">
                        <label class="form-label">Days in Office / Week</label>
                        <input type="number" min="1" max="5" name="hybridDaysOffice" class="form-control" value="3">
                    </div>
                </div>
                <div class="col-md-6">
                    <label class="form-label">Must-Have Skills (70% weight, comma-separated)</label>
                    <input type="text" name="mustHaveSkills" class="form-control" placeholder="Java, Spring Boot, MySQL">
                </div>
                <div class="col-md-6">
                    <label class="form-label">Good-to-Have Skills (30% weight, comma-separated)</label>
                    <input type="text" name="goodToHaveSkills" class="form-control" placeholder="Docker, AWS, Redis">
                </div>
                <div class="col-12">
                    <label class="form-label">Description</label>
                    <textarea name="description" rows="2" class="form-control" required></textarea>
                </div>
                <div class="col-12">
                    <button type="submit" class="btn btn-primary">Publish Job (Active 30 Days)</button>
                </div>
            </div>
        </form>
    </div>
</div>

<!-- Posted Jobs Table (Anti-Ghost Job Renewal) -->
<div class="card border-0 shadow-sm mb-4">
    <div class="card-header bg-white fw-bold">Your Posted Jobs</div>
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
            <tr>
                <th>Title</th>
                <th>Compensation</th>
                <th>Work Mode</th>
                <th>Expires In</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="job" items="${jobs}">
                <tr>
                    <td class="fw-semibold">${job.title}</td>
                    <td>&#8377;${job.minSalary} - &#8377;${job.maxSalary} LPA</td>
                    <td>${job.workMode}</td>
                    <td>
                        <span class="badge ${job.daysRemaining <= 5 ? 'bg-danger' : 'bg-secondary'}">
                            ${job.daysRemaining} days left
                        </span>
                    </td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/recruiter/renew-job" class="d-inline">
                            <input type="hidden" name="jobId" value="${job.id}">
                            <button type="submit" class="btn btn-outline-primary btn-sm btn-renew">
                                <i class="bi bi-arrow-clockwise renew-icon me-1"></i>Renew (30 Days)
                            </button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<!-- Applications Table -->
<div class="card border-0 shadow-sm">
    <div class="card-header bg-white fw-bold">Applicant Pipeline</div>
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
            <tr>
                <th>Candidate</th>
                <th>Job</th>
                <th>Status</th>
                <th>Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="app" items="${applications}">
                <tr>
                    <td>${app.candidateName} <small class="text-muted">(${app.candidateEmail})</small></td>
                    <td>${app.jobTitle}</td>
                    <td><span class="badge bg-info text-dark">${app.status}</span></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/recruiter/view-applicant?applicationId=${app.id}"
                           class="btn btn-sm btn-outline-secondary me-1">View</a>
                        <button type="button" class="btn btn-sm btn-primary"
                                data-bs-toggle="modal" data-bs-target="#statusModal"
                                data-app-id="${app.id}" data-current-status="${app.status}">
                            Update Status
                        </button>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<!-- Update Status Modal -->
<div class="modal fade" id="statusModal" tabindex="-1">
    <div class="modal-dialog">
        <form method="post" action="${pageContext.request.contextPath}/recruiter/update-status" class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title">Update Application Status</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <input type="hidden" name="applicationId" id="modalAppId">
                <label class="form-label">New Status</label>
                <select name="status" id="modalStatusSelect" class="form-select" required>
                    <option value="VIEWED">Viewed</option>
                    <option value="SHORTLISTED">Shortlisted</option>
                    <option value="INTERVIEW_SCHEDULED">Interview Scheduled</option>
                    <option value="HIRED">Hired</option>
                    <option value="REJECTED">Rejected</option>
                </select>

                <div id="rejectionReasonGroup" class="slide-expand">
                    <label class="form-label">Rejection Reason (Required)</label>
                    <select name="rejectionReason" id="rejectionReasonSelect" class="form-select">
                        <option value="">-- Select Reason --</option>
                        <option value="Skill Mismatch">Skill Mismatch</option>
                        <option value="Experience Gap">Experience Gap</option>
                        <option value="Position Filled">Position Filled</option>
                        <option value="Location/Work-Mode Mismatch">Location/Work-Mode Mismatch</option>
                    </select>
                </div>
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn btn-primary">Save Status</button>
            </div>
        </form>
    </div>
</div>

<script>
document.addEventListener("DOMContentLoaded", function () {
    // 1. Hybrid Days Slide-Toggle
    const workModeSelect = document.getElementById("workModeSelect");
    const hybridGroup = document.getElementById("hybridDaysGroup");
    const toggleHybrid = () => {
        if (workModeSelect.value === "HYBRID") {
            hybridGroup.classList.add("is-open");
        } else {
            hybridGroup.classList.remove("is-open");
        }
    };
    workModeSelect.addEventListener("change", toggleHybrid);
    toggleHybrid();

    // 2. Salary Validation + Horizontal Shake
    const postJobForm = document.getElementById("postJobForm");
    const minSal = document.getElementById("minSalary");
    const maxSal = document.getElementById("maxSalary");
    postJobForm.addEventListener("submit", function (e) {
        const minVal = parseFloat(minSal.value);
        const maxVal = parseFloat(maxSal.value);
        if (isNaN(minVal) || minVal <= 0) {
            e.preventDefault();
            triggerInputShake(minSal);
        } else if (isNaN(maxVal) || maxVal < minVal) {
            e.preventDefault();
            triggerInputShake(maxSal);
        }
    });

    // 3. Rejection Reason Slide-Expand in Modal
    const statusModal = document.getElementById("statusModal");
    const modalStatusSelect = document.getElementById("modalStatusSelect");
    const rejectionGroup = document.getElementById("rejectionReasonGroup");
    const rejectionSelect = document.getElementById("rejectionReasonSelect");

    const toggleRejection = () => {
        if (modalStatusSelect.value === "REJECTED") {
            rejectionGroup.classList.add("is-open");
            rejectionSelect.setAttribute("required", "required");
        } else {
            rejectionGroup.classList.remove("is-open");
            rejectionSelect.removeAttribute("required");
        }
    };

    modalStatusSelect.addEventListener("change", toggleRejection);
    statusModal.addEventListener("show.bs.modal", function (event) {
        const btn = event.relatedTarget;
        document.getElementById("modalAppId").value = btn.getAttribute("data-app-id");
        modalStatusSelect.value = btn.getAttribute("data-current-status") || "VIEWED";
        toggleRejection();
    });
});
</script>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
