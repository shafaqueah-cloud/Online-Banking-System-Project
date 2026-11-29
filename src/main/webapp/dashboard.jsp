<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="BankingManagementSystem.dao.BankingDAO, java.util.List" %>
<%
    Long accNumber = (Long) session.getAttribute("accountNumber");
    if (accNumber == null) {
        response.sendRedirect("index.jsp");
        return;
    }
    BankingDAO dao = new BankingDAO();
    double balance = dao.getBalance(accNumber);
    List<String[]> history = dao.getTransactionHistory(accNumber);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Banking Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-primary px-4">
    <span class="navbar-brand fw-bold">Online Banking Dashboard</span>
    <a href="auth?action=logout" class="btn btn-outline-light btn-sm">Logout</a>
</nav>

<div class="container py-4">
    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-danger"><%= request.getAttribute("error") %></div>
    <% } %>
    <% if (request.getAttribute("success") != null) { %>
        <div class="alert alert-success"><%= request.getAttribute("success") %></div>
    <% } %>

    <!-- Balance Summary -->
    <div class="card shadow-sm mb-4 p-4 bg-white">
        <div class="row align-items-center">
            <div class="col-md-6">
                <h5 class="text-muted mb-1">Account Number: <strong><%= accNumber %></strong></h5>
                <h2 class="text-success fw-bold">Balance: ₹<%= String.format("%.2f", balance) %></h2>
            </div>
            <div class="col-md-6 text-md-end">
                <button onclick="window.print()" class="btn btn-outline-secondary btn-sm">Print Statement</button>
            </div>
        </div>
    </div>

    <!-- Action Cards -->
    <div class="row g-3 mb-4">
        <div class="col-md-4">
            <div class="card shadow-sm p-3">
                <h5>Deposit</h5>
                <form action="transaction" method="post">
                    <input type="hidden" name="action" value="deposit">
                    <input type="number" step="0.01" name="amount" placeholder="Amount" class="form-control mb-2" required>
                    <input type="password" name="pin" placeholder="Security PIN" class="form-control mb-2" required>
                    <button class="btn btn-success w-100">Deposit</button>
                </form>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card shadow-sm p-3">
                <h5>Withdraw</h5>
                <form action="transaction" method="post">
                    <input type="hidden" name="action" value="withdraw">
                    <input type="number" step="0.01" name="amount" placeholder="Amount" class="form-control mb-2" required>
                    <input type="password" name="pin" placeholder="Security PIN" class="form-control mb-2" required>
                    <button class="btn btn-warning w-100">Withdraw</button>
                </form>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card shadow-sm p-3">
                <h5>Transfer Money</h5>
                <form action="transaction" method="post">
                    <input type="hidden" name="action" value="transfer">
                    <input type="number" name="receiverAccount" placeholder="Receiver Account No." class="form-control mb-2" required>
                    <input type="number" step="0.01" name="amount" placeholder="Amount" class="form-control mb-2" required>
                    <input type="password" name="pin" placeholder="Security PIN" class="form-control mb-2" required>
                    <button class="btn btn-primary w-100">Transfer</button>
                </form>
            </div>
        </div>
    </div>

    <!-- Transaction History (Extra Effort) -->
    <div class="card shadow-sm p-4">
        <h5 class="mb-3">Recent Transactions (Mini-Statement)</h5>
        <div class="table-responsive">
            <table class="table table-striped">
                <thead>
                    <tr><th>Type</th><th>Amount (₹)</th><th>Date & Time</th></tr>
                </thead>
                <tbody>
                <% for (String[] row : history) { %>
                    <tr>
                        <td><%= row[0] %></td>
                        <td><%= row[1] %></td>
                        <td><%= row[2] %></td>
                    </tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>