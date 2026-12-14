package com.smarthire.servlet;

import com.smarthire.dao.JobDAO;
import com.smarthire.model.Job;
import com.smarthire.model.User;
import com.smarthire.service.SkillMatchService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/jobs")
public class JobFeedServlet extends HttpServlet {
    private final JobDAO jobDAO = new JobDAO();
    private final SkillMatchService skillMatchService = new SkillMatchService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String keyword = req.getParameter("q");
        String workMode = req.getParameter("workMode");

        try {
            List<Job> jobs = (keyword != null || workMode != null)
                    ? jobDAO.searchJobs(keyword, workMode)
                    : jobDAO.getAllActiveJobs();

            HttpSession session = req.getSession(false);
            User user = session != null ? (User) session.getAttribute("user") : null;
            String candidateSkills = user != null ? user.getSkills() : "";

            for (Job job : jobs) {
                job.setSkillMatch(skillMatchService.calculateMatch(candidateSkills, job.getSkills()));
            }

            req.setAttribute("jobs", jobs);
            req.setAttribute("keyword", keyword);
            req.setAttribute("workMode", workMode);
            req.getRequestDispatcher("/WEB-INF/views/jobs/feed.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error loading active jobs", e);
        }
    }
}
