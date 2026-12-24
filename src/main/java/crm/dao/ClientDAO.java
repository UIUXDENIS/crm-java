package crm.dao;

import crm.database.DatabaseConnection;
import crm.models.Client;
import crm.models.ClientType;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) pentru operațiile CRUD ale Clienților.
 * Gestionează interacțiunea cu tabelul 'clients' din baza de date.
 *
 * Proiect realizat de: Stici Denis
 */
public class ClientDAO {

    private final Connection connection;

    public ClientDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    // ============================================================
    // CREATE - Adăugare client nou
    // ============================================================

    /**
     * Inserează un client nou în baza de date.
     * @param client obiectul Client de inserat
     * @return true dacă inserarea a reușit
     */
    public boolean addClient(Client client) {
        String sql = "INSERT INTO clients (name, phone, email, company, client_type, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, client.getName());
            pstmt.setString(2, client.getPhone());
            pstmt.setString(3, client.getEmail());
            pstmt.setString(4, client.getCompany());
            pstmt.setString(5, client.getClientType().name());
            pstmt.setString(6, client.getCreatedAt() != null
                    ? client.getCreatedAt().toString() : LocalDate.now().toString());
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("❌ Eroare la adăugarea clientului: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // READ - Citire clienți
    // ============================================================

    /**
     * Returnează lista completă a clienților din baza de date.
     */
    public List<Client> getAllClients() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients ORDER BY name";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la citirea clienților: " + e.getMessage());
        }
        return clients;
    }

    /**
     * Returnează un client după ID.
     */
    public Client getClientById(int id) {
        String sql = "SELECT * FROM clients WHERE id_client = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToClient(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la căutarea clientului: " + e.getMessage());
        }
        return null;
    }

    /**
     * Caută clienți după nume (parțial, case-insensitive).
     */
    public List<Client> searchByName(String name) {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients WHERE LOWER(name) LIKE LOWER(?) ORDER BY name";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + name + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la căutarea după nume: " + e.getMessage());
        }
        return clients;
    }

    /**
     * Caută clienți după telefon.
     */
    public List<Client> searchByPhone(String phone) {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients WHERE phone LIKE ? ORDER BY name";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + phone + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la căutarea după telefon: " + e.getMessage());
        }
        return clients;
    }

    /**
     * Filtrează clienții după tipul clientului.
     */
    public List<Client> filterByType(ClientType type) {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients WHERE client_type = ? ORDER BY name";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, type.name());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la filtrarea după tip: " + e.getMessage());
        }
        return clients;
    }

    // ============================================================
    // UPDATE - Modificare client
    // ============================================================

    /**
     * Actualizează datele unui client existent.
     * @param client clientul cu datele noi
     * @return true dacă actualizarea a reușit
     */
    public boolean updateClient(Client client) {
        String sql = "UPDATE clients SET name=?, phone=?, email=?, company=?, client_type=? WHERE id_client=?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, client.getName());
            pstmt.setString(2, client.getPhone());
            pstmt.setString(3, client.getEmail());
            pstmt.setString(4, client.getCompany());
            pstmt.setString(5, client.getClientType().name());
            pstmt.setInt(6, client.getId());
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("❌ Eroare la actualizarea clientului: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // DELETE - Ștergere client
    // ============================================================

    /**
     * Șterge un client după ID.
     * Tranzacțiile asociate vor fi șterse automat (CASCADE).
     * @param id ID-ul clientului de șters
     * @return true dacă ștergerea a reușit
     */
    public boolean deleteClient(int id) {
        String sql = "DELETE FROM clients WHERE id_client = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("❌ Eroare la ștergerea clientului: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // HELPER - Mapare ResultSet → Client
    // ============================================================

    private Client mapResultSetToClient(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_client");
        String name = rs.getString("name");
        String phone = rs.getString("phone");
        String email = rs.getString("email");
        String company = rs.getString("company");
        ClientType type = ClientType.fromString(rs.getString("client_type"));
        String dateStr = rs.getString("created_at");
        LocalDate createdAt = (dateStr != null) ? LocalDate.parse(dateStr) : LocalDate.now();
        return new Client(id, name, phone, email, company, type, createdAt);
    }

    /**
     * Returnează numărul total de clienți.
     */
    public int getTotalClients() {
        String sql = "SELECT COUNT(*) FROM clients";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("❌ Eroare la numărarea clienților: " + e.getMessage());
        }
        return 0;
    }
}
