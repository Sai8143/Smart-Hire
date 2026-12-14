package com.smarthire.servlet;

import com.smarthire.dao.JobDAO;
import com.smarthire.dao.UserDAO;
import com.smarthire.model.Job;
import com.smarthire.model.JobSkill;
import com.smarthire.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/recruiter/post-job")
public class PostJobServlet extends HttpServlet {
    private final JobDAO jobDAO = new JobDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null || !"RECRUITER".equalsIgnoreCase(user.getRole())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Recruiter access required.");
            return;
        }

        String title = req.getParameter("title");
        String companyName = req.getParameter("companyName");
        String location = req.getParameter("location");
        String description = req.getParameter("description");
        String workMode = req.getParameter("workMode");
        String minSalStr = req.getParameter("minSalary");
        String maxSalStr = req.getParameter("maxSalary");
        String hybridDaysStr = req.getParameter("hybridDaysOffice");

        try {
            BigDecimal minSalary = new BigDecimal(minSalStr);
            BigDecimal maxSalary = new BigDecimal(maxSalStr);

            if (minSalary.compareTo(BigDecimal.ZERO) <= 0 || maxSalary.compareTo(minSalary) < 0) {
                req.setAttribute("error", "Invalid salary range: Min salary must be > 0 and Max salary >= Min salary.");
                req.getRequestDispatcher("/recruiter/dashboard").forward(req, resp);
                return;
            }

            int hybridDays = 0;
            if ("HYBRID".equalsIgnoreCase(workMode) && hybridDaysStr != null && !hybridDaysStr.isEmpty()) {
                hybridDays = Integer.parseInt(hybridDaysStr);
            }

            Job job = new Job();
            job.setRecruiterId(user.getId());
            job.setTitle(title);
            job.setCompanyName(companyName);
            job.setLocation(location);
            job.setDescription(description);
            job.setMinSalary(minSalary);
            job.setMaxSalary(maxSalary);
            job.setWorkMode(workMode != null ? workMode.toUpperCase() : "ONSITE");
            job.setHybridDaysOffice(hybridDays);

            List<JobSkill> skills = new ArrayList<>();
            addSkillsFromCsv(req.getParameter("mustHaveSkills"), "MUST_HAVE", skills);
            addSkillsFromCsv(req.getParameter("goodToHaveSkills"), "GOOD_TO_HAVE", skills);

            jobDAO.createJob(job, skills);
            userDAO.updateLastActive(user.getId());

            resp.sendRedirect(req.getContextPath() + "/recruiter/dashboard?posted=true");
        } catch (NumberFormatException | SQLException e) {
            throw new ServletException("Failed to post job", e);
        }
    }

    private void addSkillsFromCsv(String csv, String weightType, List<JobSkill> target) {
        if (csv == null || csv.trim().isEmpty()) return;
        for (String s : csv.split(",")) {
            if (!s.trim().isEmpty()) {
                target.add(new JobSkill(s.trim(), weightType));
            }
        }
    }
}
