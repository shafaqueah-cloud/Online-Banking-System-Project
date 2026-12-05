package BankingManagementSystem.dao;

import BankingManagementSystem.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BankingDAO {

    public boolean registerUser(String fullName, String email, String password, double initialDeposit, String pin) {
        String userSql = "INSERT INTO users(full_name, email, password) VALUES (?, ?, ?)";
        String accSql = "INSERT INTO accounts(account_number, full_name, email, balance, security_pin) VALUES (?, ?, ?, ?, ?)";
        long accNumber = generateAccountNumber();

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(userSql);
                 PreparedStatement ps2 = conn.prepareStatement(accSql)) {

                ps1.setString(1, fullName);
                ps1.setString(2, email);
                ps1.setString(3, password);
                ps1.executeUpdate();

                ps2.setLong(1, accNumber);
                ps2.setString(2, fullName);
                ps2.setString(3, email);
                ps2.setDouble(4, initialDeposit);
                ps2.setString(5, pin);
                ps2.executeUpdate();

                logTransaction(conn, accNumber, "OPENING DEPOSIT", initialDeposit);
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Long authenticateUser(String email, String password) {
        String sql = "SELECT a.account_number FROM users u JOIN accounts a ON u.email = a.email WHERE u.email = ? AND u.password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong("account_number");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public double getBalance(long accountNumber) {
        String sql = "SELECT balance FROM accounts WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("balance");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public String deposit(long accountNumber, double amount, String pin) {
        if (amount <= 0) return "Amount must be greater than zero.";
        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ? AND security_pin = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, amount);
                ps.setLong(2, accountNumber);
                ps.setString(3, pin);
                if (ps.executeUpdate() > 0) {
                    logTransaction(conn, accountNumber, "DEPOSIT", amount);
                    conn.commit();
                    return "SUCCESS";
                }
            }
            conn.rollback();
            return "Invalid Security PIN.";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    public String withdraw(long accountNumber, double amount, String pin) {
        if (amount <= 0) return "Amount must be greater than zero.";
        String checkSql = "SELECT balance FROM accounts WHERE account_number = ? AND security_pin = ?";
        String updateSql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setLong(1, accountNumber);
                checkPs.setString(2, pin);
                ResultSet rs = checkPs.executeQuery();
                if (!rs.next()) return "Invalid Security PIN.";
                if (rs.getDouble("balance") < amount) return "Insufficient Balance.";

                try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                    updatePs.setDouble(1, amount);
                    updatePs.setLong(2, accountNumber);
                    updatePs.executeUpdate();
                }
                logTransaction(conn, accountNumber, "WITHDRAW", amount);
                conn.commit();
                return "SUCCESS";
            } catch (SQLException e) {
                conn.rollback();
                return "Transaction failed.";
            }
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    public String transfer(long senderAcc, long receiverAcc, double amount, String pin) {
        if (amount <= 0) return "Amount must be greater than zero.";
        if (senderAcc == receiverAcc) return "Cannot transfer to your own account.";

        String checkSql = "SELECT balance FROM accounts WHERE account_number = ? AND security_pin = ?";
        String debitSql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
        String creditSql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setLong(1, senderAcc);
                checkPs.setString(2, pin);
                ResultSet rs = checkPs.executeQuery();
                if (!rs.next()) return "Invalid Security PIN.";
                if (rs.getDouble("balance") < amount) return "Insufficient Balance.";

                try (PreparedStatement debitPs = conn.prepareStatement(debitSql);
                     PreparedStatement creditPs = conn.prepareStatement(creditSql)) {
                    debitPs.setDouble(1, amount);
                    debitPs.setLong(2, senderAcc);
                    debitPs.executeUpdate();

                    creditPs.setDouble(1, amount);
                    creditPs.setLong(2, receiverAcc);
                    int rows = creditPs.executeUpdate();
                    if (rows == 0) {
                        conn.rollback();
                        return "Receiver account not found.";
                    }
                }
                logTransaction(conn, senderAcc, "TRANSFER OUT to " + receiverAcc, amount);
                logTransaction(conn, receiverAcc, "TRANSFER IN from " + senderAcc, amount);
                conn.commit();
                return "SUCCESS";
            } catch (SQLException e) {
                conn.rollback();
                return "Transfer failed.";
            }
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    public List<String[]> getTransactionHistory(long accountNumber) {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT type, amount, created_at FROM transactions WHERE account_number = ? ORDER BY created_at DESC LIMIT 10";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("type"),
                    String.format("%.2f", rs.getDouble("amount")),
                    rs.getString("created_at")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private void logTransaction(Connection conn, long accNumber, String type, double amount) throws SQLException {
        String sql = "INSERT INTO transactions(account_number, type, amount) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accNumber);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.executeUpdate();
        }
    }

    private long generateAccountNumber() {
        String sql = "SELECT MAX(account_number) FROM accounts";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next() && rs.getLong(1) > 0) {
                return rs.getLong(1) + 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 10000100L;
    }
}