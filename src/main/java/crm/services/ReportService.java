package crm.services;

import crm.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Serviciu pentru generarea rapoartelor CRM.
 * Furnizează datele pentru cele 3 rapoarte principale plus statistici opționale.
 *
 * Proiect realizat de: Stici Denis
 */
public class ReportService {

    private final Connection connection;

    public ReportService() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    // ============================================================
    // RAPORT 1: Clienți și numărul lor de tranzacții
    // ============================================================

    /**
     * Generează lista clienților cu numărul de tranzacții.
     * Fiecare linie din rezultat este un array de String-uri:
     * [ID, Nume, Companie, Tip, Nr.Tranzacții, Total Valoare]
     */
    public List<String[]> getClientTransactionReport() {
        List<String[]> report = new ArrayList<>();
        String sql = """
            SELECT c.id_client, c.name, c.company, c.client_type,
                   COUNT(t.id_transaction) AS nr_transactions,
                   COALESCE(SUM(t.amount), 0) AS total_value
            FROM clients c
            LEFT JOIN transactions t ON c.id_client = t.id_client
            GROUP BY c.id_client, c.name, c.company, c.client_type
            ORDER BY nr_transactions DESC
            """;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                report.add(new String[]{
                    String.valueOf(rs.getInt("id_client")),
                    rs.getString("name"),
                    rs.getString("company"),
                    rs.getString("client_type"),
                    String.valueOf(rs.getInt("nr_transactions")),
                    String.format("%.2f", rs.getDouble("total_value"))
                });
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare Raport 1: " + e.getMessage());
        }
        return report;
    }

    // ============================================================
    // RAPORT 2: Total vânzări pe manager
    // ============================================================

    /**
     * Generează totalul vânzărilor pentru fiecare manager.
     * Fiecare linie: [ID, Nume Manager, Departament, Nr.Tranzacții, Total Vânzări, Nr.Finalizate]
     */
    public List<String[]> getManagerSalesReport() {
        List<String[]> report = new ArrayList<>();
        String sql = """
            SELECT m.id_manager, m.name, m.department,
                   COUNT(t.id_transaction) AS nr_transactions,
                   COALESCE(SUM(CASE WHEN t.status='COMPLETED' THEN t.amount ELSE 0 END), 0) AS total_sales,
                   COUNT(CASE WHEN t.status='COMPLETED' THEN 1 END) AS completed_count
            FROM managers m
            LEFT JOIN transactions t ON m.id_manager = t.id_manager
            GROUP BY m.id_manager, m.name, m.department
            ORDER BY total_sales DESC
            """;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                report.add(new String[]{
                    String.valueOf(rs.getInt("id_manager")),
                    rs.getString("name"),
                    rs.getString("department"),
                    String.valueOf(rs.getInt("nr_transactions")),
                    String.format("%.2f", rs.getDouble("total_sales")),
                    String.valueOf(rs.getInt("completed_count"))
                });
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare Raport 2: " + e.getMessage());
        }
        return report;
    }

    // ============================================================
    // RAPORT 3: Tranzacții filtrate după status
    // ============================================================

    /**
     * Generează lista tranzacțiilor filtrate după status.
     * Fiecare linie: [ID, Client, Manager, Sumă, Status, Dată, Descriere]
     */
    public List<String[]> getTransactionsByStatusReport(String status) {
        List<String[]> report = new ArrayList<>();
        String sql = """
            SELECT t.id_transaction, c.name AS client, m.name AS manager,
                   t.amount, t.status, t.transaction_date, t.description
            FROM transactions t
            JOIN clients c ON t.id_client = c.id_client
            JOIN managers m ON t.id_manager = m.id_manager
            WHERE t.status = ?
            ORDER BY t.transaction_date DESC
            """;
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                report.add(new String[]{
                    String.valueOf(rs.getInt("id_transaction")),
                    rs.getString("client"),
                    rs.getString("manager"),
                    String.format("%.2f", rs.getDouble("amount")),
                    rs.getString("status"),
                    rs.getString("transaction_date"),
                    rs.getString("description") != null ? rs.getString("description") : ""
                });
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare Raport 3: " + e.getMessage());
        }
        return report;
    }

    // ============================================================
    // RAPORT OPȚIONAL: Top 5 clienți după valoarea tranzacțiilor
    // ============================================================

    public List<String[]> getTop5ClientsByValue() {
        List<String[]> report = new ArrayList<>();
        String sql = """
            SELECT c.name, c.company, c.client_type,
                   COALESCE(SUM(t.amount), 0) AS total
            FROM clients c
            LEFT JOIN transactions t ON c.id_client = t.id_client
            WHERE t.status = 'COMPLETED'
            GROUP BY c.id_client
            ORDER BY total DESC
            LIMIT 5
            """;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                report.add(new String[]{
                    rs.getString("name"),
                    rs.getString("company"),
                    rs.getString("client_type"),
                    String.format("%.2f", rs.getDouble("total"))
                });
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare Top5: " + e.getMessage());
        }
        return report;
    }

    // ============================================================
    // STATISTICI GENERALE (Dashboard)
    // ============================================================

    public int[] getDashboardStats() {
        // [totalClients, totalManagers, totalTransactions]
        int[] stats = new int[3];
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) FROM clients");
            if (rs1.next()) stats[0] = rs1.getInt(1);
            ResultSet rs2 = stmt.executeQuery("SELECT COUNT(*) FROM managers");
            if (rs2.next()) stats[1] = rs2.getInt(1);
            ResultSet rs3 = stmt.executeQuery("SELECT COUNT(*) FROM transactions");
            if (rs3.next()) stats[2] = rs3.getInt(1);
        } catch (SQLException e) {
            System.err.println("❌ Eroare statistici: " + e.getMessage());
        }
        return stats;
    }

    public double getTotalCompletedSales() {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE status='COMPLETED'";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("❌ Eroare total vânzări: " + e.getMessage());
        }
        return 0.0;
    }

    // ============================================================
    // RAPORT OPȚIONAL: Vânzări pe lună
    // ============================================================

    public List<String[]> getMonthlySalesReport() {
        List<String[]> report = new ArrayList<>();
        String sql = """
            SELECT strftime('%Y-%m', transaction_date) AS month,
                   COUNT(*) AS count,
                   SUM(amount) AS total
            FROM transactions
            WHERE status = 'COMPLETED'
            GROUP BY month
            ORDER BY month DESC
            LIMIT 12
            """;
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                report.add(new String[]{
                    rs.getString("month"),
                    String.valueOf(rs.getInt("count")),
                    String.format("%.2f", rs.getDouble("total"))
                });
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare vânzări lunare: " + e.getMessage());
        }
        return report;
    }
}
