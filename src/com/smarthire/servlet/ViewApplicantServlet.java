package com.smarthire.servlet;

import com.smarthire.dao.ApplicationDAO;
import com.smarthire.model.Application;
import com.smarthire.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/recruiter/view-applicant")
public class ViewApplicantServlet extends HttpServlet {
    private final ApplicationDAO applicationDAO = new ApplicationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null || !"RECRUITER".equalsIgnoreCase(user.getRole())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Recruiter access required.");
            return;
        }

        try {
            int applicationId = Integer.parseInt(req.getParameter("applicationId"));
            // Automatically update status from APPLIED to VIEWED
            applicationDAO.markAsViewedIfApplied(applicationId);
            Application app = applicationDAO.getApplicationById(applicationId);
            req.setAttribute("application", app);
            req.getRequestDispatcher("/WEB-INF/views/recruiter/applicant-detail.jsp").forward(req, resp);
        } catch (NumberFormatException | SQLException e) {
            throw new ServletException("Error viewing applicant", e);
        }
    }
}
