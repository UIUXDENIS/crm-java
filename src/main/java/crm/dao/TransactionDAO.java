package crm.dao;

import crm.database.DatabaseConnection;
import crm.models.Transaction;
import crm.models.TransactionStatus;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pentru operațiile CRUD ale Tranzacțiilor.
 * Include filtrări avansate.
 *
 * Proiect realizat de: Stici Denis
 */
public class TransactionDAO {

    private final Connection connection;

    public TransactionDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    // ============================================================
    // CREATE - Adăugare tranzacție
    // ============================================================

    /**
     * Inserează o tranzacție nouă.
     * @return true dacă inserarea a reușit
     */
    public boolean addTransaction(Transaction t) {
        String sql = "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, t.getClientId());
            pstmt.setInt(2, t.getManagerId());
            pstmt.setDouble(3, t.getAmount());
            pstmt.setString(4, t.getStatus().name());
            pstmt.setString(5, t.getTransactionDate() != null
                    ? t.getTransactionDate().toString() : LocalDate.now().toString());
            pstmt.setString(6, t.getDescription());
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("❌ Eroare la adăugarea tranzacției: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // READ - Citire tranzacții (cu JOIN pentru nume client/manager)
    // ============================================================

    /**
     * Returnează toate tranzacțiile cu numele clientului și managerului.
     */
    public List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        String sql = """
            SELECT t.*, c.name AS client_name, m.name AS manager_name
            FROM transactions t
            JOIN clients c ON t.id_client = c.id_client
            JOIN managers m ON t.id_manager = m.id_manager
            ORDER BY t.transaction_date DESC
            """;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToTransaction(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la citirea tranzacțiilor: " + e.getMessage());
        }
        return list;
    }

    /**
     * Returnează o tranzacție după ID.
     */
    public Transaction getTransactionById(int id) {
        String sql = """
            SELECT t.*, c.name AS client_name, m.name AS manager_name
            FROM transactions t
            JOIN clients c ON t.id_client = c.id_client
            JOIN managers m ON t.id_manager = m.id_manager
            WHERE t.id_transaction = ?
            """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return mapResultSetToTransaction(rs);
        } catch (SQLException e) {
            System.err.println("❌ Eroare la căutarea tranzacției: " + e.getMessage());
        }
        return null;
    }

    /**
     * Filtrează tranzacțiile după status.
     */
    public List<Transaction> filterByStatus(TransactionStatus status) {
        List<Transaction> list = new ArrayList<>();
        String sql = """
            SELECT t.*, c.name AS client_name, m.name AS manager_name
            FROM transactions t
            JOIN clients c ON t.id_client = c.id_client
            JOIN managers m ON t.id_manager = m.id_manager
            WHERE t.status = ?
            ORDER BY t.transaction_date DESC
            """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) list.add(mapResultSetToTransaction(rs));
        } catch (SQLException e) {
            System.err.println("❌ Eroare la filtrarea după status: " + e.getMessage());
        }
        return list;
    }

    /**
     * Filtrează tranzacțiile după manager.
     */
    public List<Transaction> filterByManager(int managerId) {
        List<Transaction> list = new ArrayList<>();
        String sql = """
            SELECT t.*, c.name AS client_name, m.name AS manager_name
            FROM transactions t
            JOIN clients c ON t.id_client = c.id_client
            JOIN managers m ON t.id_manager = m.id_manager
            WHERE t.id_manager = ?
            ORDER BY t.transaction_date DESC
            """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, managerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) list.add(mapResultSetToTransaction(rs));
        } catch (SQLException e) {
            System.err.println("❌ Eroare la filtrarea după manager: " + e.getMessage());
        }
        return list;
    }

    /**
     * Filtrează tranzacțiile după interval de dată.
     */
    public List<Transaction> filterByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Transaction> list = new ArrayList<>();
        String sql = """
            SELECT t.*, c.name AS client_name, m.name AS manager_name
            FROM transactions t
            JOIN clients c ON t.id_client = c.id_client
            JOIN managers m ON t.id_manager = m.id_manager
            WHERE t.transaction_date BETWEEN ? AND ?
            ORDER BY t.transaction_date DESC
            """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, startDate.toString());
            pstmt.setString(2, endDate.toString());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) list.add(mapResultSetToTransaction(rs));
        } catch (SQLException e) {
            System.err.println("❌ Eroare la filtrarea după dată: " + e.getMessage());
        }
        return list;
    }

    /**
     * Filtrează tranzacțiile după sumă minimă/maximă.
     */
    public List<Transaction> filterByAmountRange(double minAmount, double maxAmount) {
        List<Transaction> list = new ArrayList<>();
        String sql = """
            SELECT t.*, c.name AS client_name, m.name AS manager_name
            FROM transactions t
            JOIN clients c ON t.id_client = c.id_client
            JOIN managers m ON t.id_manager = m.id_manager
            WHERE t.amount BETWEEN ? AND ?
            ORDER BY t.amount DESC
            """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDouble(1, minAmount);
            pstmt.setDouble(2, maxAmount);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) list.add(mapResultSetToTransaction(rs));
        } catch (SQLException e) {
            System.err.println("❌ Eroare la filtrarea după sumă: " + e.getMessage());
        }
        return list;
    }

    // ============================================================
    // UPDATE - Modificare tranzacție
    // ============================================================

    /**
     * Actualizează o tranzacție existentă.
     * @return true dacă actualizarea a reușit
     */
    public boolean updateTransaction(Transaction t) {
        String sql = "UPDATE transactions SET id_client=?, id_manager=?, amount=?, status=?, transaction_date=?, description=? WHERE id_transaction=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, t.getClientId());
            pstmt.setInt(2, t.getManagerId());
            pstmt.setDouble(3, t.getAmount());
            pstmt.setString(4, t.getStatus().name());
            pstmt.setString(5, t.getTransactionDate().toString());
            pstmt.setString(6, t.getDescription());
            pstmt.setInt(7, t.getId());
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("❌ Eroare la actualizarea tranzacției: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // DELETE - Ștergere tranzacție
    // ============================================================

    /**
     * Șterge o tranzacție după ID.
     * @return true dacă ștergerea a reușit
     */
    public boolean deleteTransaction(int id) {
        String sql = "DELETE FROM transactions WHERE id_transaction = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("❌ Eroare la ștergerea tranzacției: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // STATISTICI
    // ============================================================

    public int getTotalTransactions() {
        String sql = "SELECT COUNT(*) FROM transactions";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("❌ Eroare: " + e.getMessage());
        }
        return 0;
    }

    public double getTotalSales() {
        String sql = "SELECT SUM(amount) FROM transactions WHERE status = 'COMPLETED'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("❌ Eroare: " + e.getMessage());
        }
        return 0.0;
    }

    // ============================================================
    // HELPER
    // ============================================================

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction t = new Transaction(
            rs.getInt("id_transaction"),
            rs.getInt("id_client"),
            rs.getInt("id_manager"),
            rs.getDouble("amount"),
            TransactionStatus.fromString(rs.getString("status")),
            LocalDate.parse(rs.getString("transaction_date")),
            rs.getString("description")
        );
        try {
            t.setClientName(rs.getString("client_name"));
            t.setManagerName(rs.getString("manager_name"));
        } catch (SQLException ignored) {}
        return t;
    }
}
