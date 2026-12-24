package crm.dao;

import crm.database.DatabaseConnection;
import crm.models.Manager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pentru operațiile CRUD ale Managerilor.
 * Gestionează interacțiunea cu tabelul 'managers' din baza de date.
 *
 * Proiect realizat de: Stici Denis
 */
public class ManagerDAO {

    private final Connection connection;

    public ManagerDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    // ============================================================
    // CREATE - Adăugare manager nou
    // ============================================================

    /**
     * Inserează un manager nou în baza de date.
     * @param manager obiectul Manager de inserat
     * @return true dacă inserarea a reușit
     */
    public boolean addManager(Manager manager) {
        String sql = "INSERT INTO managers (name, phone, email, department) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, manager.getName());
            pstmt.setString(2, manager.getPhone());
            pstmt.setString(3, manager.getEmail());
            pstmt.setString(4, manager.getDepartment());
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("❌ Eroare la adăugarea managerului: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // READ - Citire manageri
    // ============================================================

    /**
     * Returnează lista completă a managerilor.
     */
    public List<Manager> getAllManagers() {
        List<Manager> managers = new ArrayList<>();
        String sql = "SELECT * FROM managers ORDER BY name";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                managers.add(mapResultSetToManager(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la citirea managerilor: " + e.getMessage());
        }
        return managers;
    }

    /**
     * Returnează un manager după ID.
     */
    public Manager getManagerById(int id) {
        String sql = "SELECT * FROM managers WHERE id_manager = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToManager(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la căutarea managerului: " + e.getMessage());
        }
        return null;
    }

    /**
     * Caută manageri după nume.
     */
    public List<Manager> searchByName(String name) {
        List<Manager> managers = new ArrayList<>();
        String sql = "SELECT * FROM managers WHERE LOWER(name) LIKE LOWER(?) ORDER BY name";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + name + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                managers.add(mapResultSetToManager(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la căutarea după nume: " + e.getMessage());
        }
        return managers;
    }

    /**
     * Filtrează managerii după departament.
     */
    public List<Manager> filterByDepartment(String department) {
        List<Manager> managers = new ArrayList<>();
        String sql = "SELECT * FROM managers WHERE LOWER(department) LIKE LOWER(?) ORDER BY name";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + department + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                managers.add(mapResultSetToManager(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la filtrarea după departament: " + e.getMessage());
        }
        return managers;
    }

    // ============================================================
    // UPDATE - Modificare manager
    // ============================================================

    /**
     * Actualizează datele unui manager existent.
     * @return true dacă actualizarea a reușit
     */
    public boolean updateManager(Manager manager) {
        String sql = "UPDATE managers SET name=?, phone=?, email=?, department=? WHERE id_manager=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, manager.getName());
            pstmt.setString(2, manager.getPhone());
            pstmt.setString(3, manager.getEmail());
            pstmt.setString(4, manager.getDepartment());
            pstmt.setInt(5, manager.getId());
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("❌ Eroare la actualizarea managerului: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // DELETE - Ștergere manager
    // ============================================================

    /**
     * Șterge un manager după ID.
     * @return true dacă ștergerea a reușit
     */
    public boolean deleteManager(int id) {
        String sql = "DELETE FROM managers WHERE id_manager = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("❌ Eroare la ștergerea managerului: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // HELPER
    // ============================================================

    private Manager mapResultSetToManager(ResultSet rs) throws SQLException {
        return new Manager(
            rs.getInt("id_manager"),
            rs.getString("name"),
            rs.getString("phone"),
            rs.getString("email"),
            rs.getString("department")
        );
    }

    /**
     * Returnează numărul total de manageri.
     */
    public int getTotalManagers() {
        String sql = "SELECT COUNT(*) FROM managers";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("❌ Eroare la numărarea managerilor: " + e.getMessage());
        }
        return 0;
    }
}
