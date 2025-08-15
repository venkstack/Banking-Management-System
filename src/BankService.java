import java.sql.*;
import java.util.*;

public class BankService {

    public boolean register(String username, String password) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO users(username, password) VALUES(?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error: Username might already exist.");
            return false;
        }
    }

    public User login(String username, String password) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("username"), rs.getDouble("balance"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void deposit(User user, double amount) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE users SET balance = balance + ? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, amount);
            ps.setInt(2, user.getId());
            ps.executeUpdate();

            recordTransaction(user.getId(), "Deposit", amount);
            user.setBalance(user.getBalance() + amount);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void withdraw(User user, double amount) {
        if (user.getBalance() < amount) {
            System.out.println("Insufficient balance.");
            return;
        }
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE users SET balance = balance - ? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, amount);
            ps.setInt(2, user.getId());
            ps.executeUpdate();

            recordTransaction(user.getId(), "Withdraw", amount);
            user.setBalance(user.getBalance() - amount);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void checkBalance(User user) {
        System.out.println("Current Balance: ₹" + user.getBalance());
    }

    public void viewTransactions(User user) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM transactions WHERE user_id=? ORDER BY date DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, user.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                System.out.println(rs.getTimestamp("date") + " | " + rs.getString("type") + " | ₹" + rs.getDouble("amount"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void recordTransaction(int userId, String type, double amount) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO transactions(user_id, type, amount) VALUES(?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
