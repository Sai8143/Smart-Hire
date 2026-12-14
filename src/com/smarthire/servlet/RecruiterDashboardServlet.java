package com.smarthire.servlet;

import com.smarthire.dao.ApplicationDAO;
import com.smarthire.dao.JobDAO;
import com.smarthire.model.Application;
import com.smarthire.model.Job;
import com.smarthire.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/recruiter/dashboard")
public class RecruiterDashboardServlet extends HttpServlet {
    private final JobDAO jobDAO = new JobDAO();
    private final ApplicationDAO applicationDAO = new ApplicationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null || !"RECRUITER".equalsIgnoreCase(user.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/jobs");
            return;
        }

        try {
            List<Job> jobs = jobDAO.getJobsByRecruiter(user.getId());
            List<Application> applications = applicationDAO.getApplicationsByRecruiter(user.getId());
            req.setAttribute("jobs", jobs);
            req.setAttribute("applications", applications);
            req.getRequestDispatcher("/WEB-INF/views/recruiter/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error loading recruiter dashboard", e);
        }
    }
}
