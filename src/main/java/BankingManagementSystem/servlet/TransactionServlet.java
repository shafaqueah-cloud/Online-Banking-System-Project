package BankingManagementSystem.servlet;

import BankingManagementSystem.dao.BankingDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/transaction")
public class TransactionServlet extends HttpServlet {
    private BankingDAO dao;

    @Override
    public void init() {
        dao = new BankingDAO();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("accountNumber") == null) {
            resp.sendRedirect("index.jsp");
            return;
        }

        long accNumber = (Long) session.getAttribute("accountNumber");
        String action = req.getParameter("action");
        double amount = Double.parseDouble(req.getParameter("amount"));
        String pin = req.getParameter("pin");
        String result;

        switch (action) {
            case "deposit":
                result = dao.deposit(accNumber, amount, pin);
                break;
            case "withdraw":
                result = dao.withdraw(accNumber, amount, pin);
                break;
            case "transfer":
                long receiverAcc = Long.parseLong(req.getParameter("receiverAccount"));
                result = dao.transfer(accNumber, receiverAcc, amount, pin);
                break;
            default:
                result = "Invalid action.";
        }

        if ("SUCCESS".equals(result)) {
            req.setAttribute("success", "Transaction completed successfully!");
        } else {
            req.setAttribute("error", result);
        }
        req.getRequestDispatcher("dashboard.jsp").forward(req, resp);
    }
}