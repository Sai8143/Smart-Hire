package com.smarthire.servlet;

import com.smarthire.dao.ApplicationDAO;
import com.smarthire.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/recruiter/update-status")
public class UpdateApplicationStatusServlet extends HttpServlet {
    private final ApplicationDAO applicationDAO = new ApplicationDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null || !"RECRUITER".equalsIgnoreCase(user.getRole())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Recruiter access required.");
            return;
        }

        try {
            int applicationId = Integer.parseInt(req.getParameter("applicationId"));
            String status = req.getParameter("status");
            String rejectionReason = req.getParameter("rejectionReason");

            if ("REJECTED".equalsIgnoreCase(status) && (rejectionReason == null || rejectionReason.trim().isEmpty())) {
                resp.sendRedirect(req.getContextPath() + "/recruiter/dashboard?error=rejection_reason_required");
                return;
            }

            applicationDAO.updateStatus(applicationId, status, rejectionReason);
            resp.sendRedirect(req.getContextPath() + "/recruiter/dashboard?statusUpdated=true");
        } catch (NumberFormatException | SQLException e) {
            throw new ServletException("Error updating application status", e);
        }
    }
}
