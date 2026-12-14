package com.smarthire.servlet;

import com.smarthire.dao.JobDAO;
import com.smarthire.dao.UserDAO;
import com.smarthire.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/recruiter/renew-job")
public class RenewJobServlet extends HttpServlet {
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

        try {
            int jobId = Integer.parseInt(req.getParameter("jobId"));
            jobDAO.renewJob(jobId, user.getId());
            userDAO.updateLastActive(user.getId());
            resp.sendRedirect(req.getContextPath() + "/recruiter/dashboard?renewed=true");
        } catch (NumberFormatException | SQLException e) {
            throw new ServletException("Error renewing job", e);
        }
    }
}
