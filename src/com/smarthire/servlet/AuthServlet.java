package com.smarthire.servlet;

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

@WebServlet({"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/logout".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session != null) session.invalidate();
            resp.sendRedirect(req.getContextPath() + "/jobs");
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        try {
            if ("/login".equals(path)) {
                String email = req.getParameter("email");
                String password = req.getParameter("password");
                User user = userDAO.authenticate(email, password);
                if (user == null) {
                    req.setAttribute("error", "Invalid email or password.");
                    req.getRequestDispatcher("/login.jsp").forward(req, resp);
                    return;
                }
                if ("RECRUITER".equalsIgnoreCase(user.getRole())) {
                    userDAO.updateLastActive(user.getId());
                }
                req.getSession(true).setAttribute("user", user);
                redirectByRole(user, req, resp);
            } else if ("/register".equals(path)) {
                String fullName = req.getParameter("fullName");
                String email = req.getParameter("email");
                String password = req.getParameter("password");
                String role = req.getParameter("role");
                String skills = req.getParameter("skills");
                String companyName = req.getParameter("companyName");

                User user = userDAO.register(fullName, email, password, role, skills, companyName);
                req.getSession(true).setAttribute("user", user);
                redirectByRole(user, req, resp);
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Authentication error: " + e.getMessage());
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }

    private void redirectByRole(User user, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if ("RECRUITER".equalsIgnoreCase(user.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/recruiter/dashboard");
        } else if ("CANDIDATE".equalsIgnoreCase(user.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/candidate/dashboard");
        } else {
            resp.sendRedirect(req.getContextPath() + "/jobs");
        }
    }
}
