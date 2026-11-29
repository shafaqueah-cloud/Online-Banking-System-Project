package BankingManagementSystem.servlet;

import BankingManagementSystem.dao.BankingDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/auth")
public class AuthServlet extends HttpServlet {
    private BankingDAO dao;

    @Override
    public void init() throws ServletException {
        dao = new BankingDAO();
        System.out.println("AuthServlet initialized.");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("register".equals(action)) {
            String name = req.getParameter("fullName");
            String email = req.getParameter("email");
            String password = req.getParameter("password");
            double deposit = Double.parseDouble(req.getParameter("initialDeposit"));
            String pin = req.getParameter("pin");

            boolean created = dao.registerUser(name, email, password, deposit, pin);
            if (created) {
                req.setAttribute("success", "Account created successfully! Please login.");
            } else {
                req.setAttribute("error", "Registration failed. Email may already exist.");
            }
            req.getRequestDispatcher("index.jsp").forward(req, resp);

        } else if ("login".equals(action)) {
            String email = req.getParameter("email");
            String password = req.getParameter("password");
            Long accNumber = dao.authenticateUser(email, password);

            if (accNumber != null) {
                HttpSession session = req.getSession();
                session.setAttribute("accountNumber", accNumber);
                session.setAttribute("email", email);
                resp.sendRedirect("dashboard.jsp");
            } else {
                req.setAttribute("error", "Invalid email or password.");
                req.getRequestDispatcher("index.jsp").forward(req, resp);
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("logout".equals(req.getParameter("action"))) {
            HttpSession session = req.getSession(false);
            if (session != null) session.invalidate();
            resp.sendRedirect("index.jsp");
        }
    }

    @Override
    public void destroy() {
        System.out.println("AuthServlet destroyed.");
    }
}