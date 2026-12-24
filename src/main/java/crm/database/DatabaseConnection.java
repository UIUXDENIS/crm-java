package crm.database;

import java.sql.*;

/**
 * Clasa pentru gestionarea conexiunii cu baza de date SQLite.
 * Implementează pattern-ul Singleton pentru o singură conexiune.
 *
 * Proiect realizat de: Stici Denis
 */
public class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:crm_database.db";
    private static DatabaseConnection instance;
    private Connection connection;

    // Constructor privat - Singleton
    private DatabaseConnection() {
        try {
            // Înregistrăm driver-ul SQLite
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
            System.out.println("✅ Conexiune la baza de date stabilită.");
            initializeDatabase();
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Driver SQLite negăsit: " + e.getMessage());
            throw new RuntimeException("Driver SQLite lipsă.", e);
        } catch (SQLException e) {
            System.err.println("❌ Eroare la conectarea bazei de date: " + e.getMessage());
            throw new RuntimeException("Conexiune eșuată.", e);
        }
    }

    // Metodă statică Singleton
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
                connection.createStatement().execute("PRAGMA foreign_keys = ON");
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la reconectare: " + e.getMessage());
        }
        return connection;
    }

    /**
     * Inițializează baza de date: creează tabelele și inserează date de test.
     */
    private void initializeDatabase() {
        createTables();
        insertTestData();
    }

    /**
     * Creează tabelele dacă nu există.
     */
    private void createTables() {
        String createClients = """
            CREATE TABLE IF NOT EXISTS clients (
                id_client    INTEGER PRIMARY KEY AUTOINCREMENT,
                name         TEXT NOT NULL,
                phone        TEXT,
                email        TEXT,
                company      TEXT,
                client_type  TEXT DEFAULT 'REGULAR',
                created_at   TEXT DEFAULT (date('now'))
            );
            """;

        String createManagers = """
            CREATE TABLE IF NOT EXISTS managers (
                id_manager   INTEGER PRIMARY KEY AUTOINCREMENT,
                name         TEXT NOT NULL,
                phone        TEXT,
                email        TEXT,
                department   TEXT
            );
            """;

        String createTransactions = """
            CREATE TABLE IF NOT EXISTS transactions (
                id_transaction   INTEGER PRIMARY KEY AUTOINCREMENT,
                id_client        INTEGER NOT NULL,
                id_manager       INTEGER NOT NULL,
                amount           REAL NOT NULL,
                status           TEXT DEFAULT 'PENDING',
                transaction_date TEXT DEFAULT (date('now')),
                description      TEXT,
                FOREIGN KEY (id_client)  REFERENCES clients(id_client)  ON DELETE CASCADE,
                FOREIGN KEY (id_manager) REFERENCES managers(id_manager) ON DELETE CASCADE
            );
            """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createClients);
            stmt.execute(createManagers);
            stmt.execute(createTransactions);
            System.out.println("✅ Tabele create cu succes.");
        } catch (SQLException e) {
            System.err.println("❌ Eroare la crearea tabelelor: " + e.getMessage());
        }
    }

    /**
     * Inserează date de test dacă tabelele sunt goale.
     */
    private void insertTestData() {
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM clients");
            if (rs.next() && rs.getInt(1) == 0) {
                insertSampleData();
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la verificarea datelor de test: " + e.getMessage());
        }
    }

    private void insertSampleData() {
        String[] clientSQL = {
            "INSERT INTO clients (name, phone, email, company, client_type, created_at) VALUES ('Ion Popescu', '069123456', 'ion.popescu@example.com', 'TechSoft SRL', 'VIP', '2024-01-15')",
            "INSERT INTO clients (name, phone, email, company, client_type, created_at) VALUES ('Maria Ionescu', '068234567', 'maria.ionescu@example.com', 'BizGroup SA', 'PREMIUM', '2024-02-20')",
            "INSERT INTO clients (name, phone, email, company, client_type, created_at) VALUES ('Andrei Lupu', '067345678', 'andrei.lupu@example.com', 'StartupMD', 'REGULAR', '2024-03-10')",
            "INSERT INTO clients (name, phone, email, company, client_type, created_at) VALUES ('Elena Dobre', '069456789', 'elena.dobre@example.com', 'Dobre & Co', 'VIP', '2024-04-05')",
            "INSERT INTO clients (name, phone, email, company, client_type, created_at) VALUES ('Vasile Marin', '068567890', 'vasile.marin@example.com', 'Marin Trade', 'PREMIUM', '2024-05-12')",
            "INSERT INTO clients (name, phone, email, company, client_type, created_at) VALUES ('Cristina Pavel', '067678901', 'cristina.pavel@example.com', 'WebDesign Pro', 'REGULAR', '2024-06-01')",
            "INSERT INTO clients (name, phone, email, company, client_type, created_at) VALUES ('Dumitru Radu', '069789012', 'dumitru.radu@example.com', 'NetService SRL', 'VIP', '2024-07-18')",
            "INSERT INTO clients (name, phone, email, company, client_type, created_at) VALUES ('Alina Stoica', '068890123', 'alina.stoica@example.com', 'ShopOnline MD', 'PREMIUM', '2024-08-25')"
        };

        String[] managerSQL = {
            "INSERT INTO managers (name, phone, email, department) VALUES ('Alexandru Grigore', '069111222', 'alex.grigore@example.com', 'Vânzări')",
            "INSERT INTO managers (name, phone, email, department) VALUES ('Natalia Ciobanu', '068222333', 'natalia.ciobanu@example.com', 'Marketing')",
            "INSERT INTO managers (name, phone, email, department) VALUES ('Bogdan Lazăr', '067333444', 'bogdan.lazar@example.com', 'Suport Clienți')",
            "INSERT INTO managers (name, phone, email, department) VALUES ('Tatiana Rusu', '069444555', 'tatiana.rusu@example.com', 'Vânzări')",
            "INSERT INTO managers (name, phone, email, department) VALUES ('Mihai Balan', '068555666', 'mihai.balan@example.com', 'Tehnic')"
        };

        String[] transactionSQL = {
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (1, 1, 15000.00, 'COMPLETED', '2024-02-10', 'Contract software dezvoltare')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (2, 2, 8500.50, 'COMPLETED', '2024-02-15', 'Campanie publicitară Q1')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (3, 1, 3200.00, 'PENDING', '2024-03-01', 'Licențe software anuale')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (4, 3, 22000.00, 'COMPLETED', '2024-03-20', 'Implementare sistem CRM')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (5, 4, 6750.00, 'PENDING', '2024-04-05', 'Consultanță business')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (1, 2, 9000.00, 'COMPLETED', '2024-04-15', 'Reînnoire contract premium')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (6, 5, 4500.00, 'CANCELED', '2024-05-01', 'Design website corporate')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (7, 1, 18000.00, 'COMPLETED', '2024-05-20', 'Proiect infrastructură IT')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (8, 3, 11200.00, 'PENDING', '2024-06-10', 'Extindere servicii cloud')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (2, 4, 5300.00, 'COMPLETED', '2024-06-25', 'Training angajați')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (3, 2, 7800.00, 'CANCELED', '2024-07-05', 'Proiect anulat - buget insuficient')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (4, 5, 13500.00, 'COMPLETED', '2024-07-18', 'Upgrade sistem ERP')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (5, 1, 9900.00, 'COMPLETED', '2024-08-01', 'Audit securitate IT')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (6, 3, 2100.00, 'PENDING', '2024-08-15', 'Mentenanță lunară')",
            "INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES (7, 2, 16400.00, 'COMPLETED', '2024-09-01', 'Soluție e-commerce completă')"
        };

        try (Statement stmt = connection.createStatement()) {
            for (String sql : clientSQL) stmt.execute(sql);
            for (String sql : managerSQL) stmt.execute(sql);
            for (String sql : transactionSQL) stmt.execute(sql);
            System.out.println("✅ Date de test inserate cu succes.");
        } catch (SQLException e) {
            System.err.println("❌ Eroare la inserarea datelor de test: " + e.getMessage());
        }
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✅ Conexiunea la baza de date a fost închisă.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Eroare la închiderea conexiunii: " + e.getMessage());
        }
    }
}
