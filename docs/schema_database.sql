-- =====================================================
--  SCRIPT SQL - Sistem CRM
--  Baza de date: crm_database.db (SQLite)
--  Proiect realizat de: Stici Denis
-- =====================================================

-- Activăm cheile externe (SQLite specific)
PRAGMA foreign_keys = ON;

-- ─────────────────────────────────────────────────────
-- ȘTERGEREA TABELELOR (dacă există deja)
-- ─────────────────────────────────────────────────────
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS clients;
DROP TABLE IF EXISTS managers;

-- ─────────────────────────────────────────────────────
-- TABELUL 1: clients
-- Stochează datele clienților CRM
-- ─────────────────────────────────────────────────────
CREATE TABLE clients (
    id_client    INTEGER  PRIMARY KEY AUTOINCREMENT,
    name         TEXT     NOT NULL,
    phone        TEXT,
    email        TEXT,
    company      TEXT,
    client_type  TEXT     DEFAULT 'REGULAR'
                          CHECK(client_type IN ('REGULAR', 'PREMIUM', 'VIP')),
    created_at   TEXT     DEFAULT (date('now'))
);

-- ─────────────────────────────────────────────────────
-- TABELUL 2: managers
-- Stochează datele managerilor de vânzări
-- ─────────────────────────────────────────────────────
CREATE TABLE managers (
    id_manager   INTEGER  PRIMARY KEY AUTOINCREMENT,
    name         TEXT     NOT NULL,
    phone        TEXT,
    email        TEXT,
    department   TEXT
);

-- ─────────────────────────────────────────────────────
-- TABELUL 3: transactions
-- Înregistrează tranzacțiile dintre clienți și manageri
-- ─────────────────────────────────────────────────────
CREATE TABLE transactions (
    id_transaction   INTEGER  PRIMARY KEY AUTOINCREMENT,
    id_client        INTEGER  NOT NULL,
    id_manager       INTEGER  NOT NULL,
    amount           REAL     NOT NULL CHECK(amount > 0),
    status           TEXT     DEFAULT 'PENDING'
                              CHECK(status IN ('PENDING', 'COMPLETED', 'CANCELED')),
    transaction_date TEXT     DEFAULT (date('now')),
    description      TEXT,

    -- Chei externe cu ștergere în cascadă
    FOREIGN KEY (id_client)  REFERENCES clients(id_client)   ON DELETE CASCADE,
    FOREIGN KEY (id_manager) REFERENCES managers(id_manager) ON DELETE CASCADE
);

-- ─────────────────────────────────────────────────────
-- DATE DE TEST: clients (8 clienți)
-- ─────────────────────────────────────────────────────
INSERT INTO clients (name, phone, email, company, client_type, created_at) VALUES
    ('Ion Popescu',     '069123456', 'ion.popescu@example.com',    'TechSoft SRL',     'VIP',     '2024-01-15'),
    ('Maria Ionescu',   '068234567', 'maria.ionescu@example.com',  'BizGroup SA',      'PREMIUM', '2024-02-20'),
    ('Andrei Lupu',     '067345678', 'andrei.lupu@example.com',     'StartupMD',        'REGULAR', '2024-03-10'),
    ('Elena Dobre',     '069456789', 'elena.dobre@example.com',   'Dobre & Co',       'VIP',     '2024-04-05'),
    ('Vasile Marin',    '068567890', 'vasile.marin@example.com',    'Marin Trade',      'PREMIUM', '2024-05-12'),
    ('Cristina Pavel',  '067678901', 'cristina.pavel@example.com',    'WebDesign Pro',    'REGULAR', '2024-06-01'),
    ('Dumitru Radu',    '069789012', 'dumitru.radu@example.com',      'NetService SRL',   'VIP',     '2024-07-18'),
    ('Alina Stoica',    '068890123', 'alina.stoica@example.com',     'ShopOnline MD',    'PREMIUM', '2024-08-25');

-- ─────────────────────────────────────────────────────
-- DATE DE TEST: managers (5 manageri)
-- ─────────────────────────────────────────────────────
INSERT INTO managers (name, phone, email, department) VALUES
    ('Alexandru Grigore', '069111222', 'alex.grigore@example.com',    'Vânzări'),
    ('Natalia Ciobanu',   '068222333', 'natalia.ciobanu@example.com', 'Marketing'),
    ('Bogdan Lazăr',      '067333444', 'bogdan.lazar@example.com',    'Suport Clienți'),
    ('Tatiana Rusu',      '069444555', 'tatiana.rusu@example.com',    'Vânzări'),
    ('Mihai Balan',       '068555666', 'mihai.balan@example.com',     'Tehnic');

-- ─────────────────────────────────────────────────────
-- DATE DE TEST: transactions (15 tranzacții)
-- ─────────────────────────────────────────────────────
INSERT INTO transactions (id_client, id_manager, amount, status, transaction_date, description) VALUES
    (1, 1, 15000.00, 'COMPLETED', '2024-02-10', 'Contract software dezvoltare'),
    (2, 2,  8500.50, 'COMPLETED', '2024-02-15', 'Campanie publicitară Q1'),
    (3, 1,  3200.00, 'PENDING',   '2024-03-01', 'Licențe software anuale'),
    (4, 3, 22000.00, 'COMPLETED', '2024-03-20', 'Implementare sistem CRM'),
    (5, 4,  6750.00, 'PENDING',   '2024-04-05', 'Consultanță business'),
    (1, 2,  9000.00, 'COMPLETED', '2024-04-15', 'Reînnoire contract premium'),
    (6, 5,  4500.00, 'CANCELED',  '2024-05-01', 'Design website corporate'),
    (7, 1, 18000.00, 'COMPLETED', '2024-05-20', 'Proiect infrastructură IT'),
    (8, 3, 11200.00, 'PENDING',   '2024-06-10', 'Extindere servicii cloud'),
    (2, 4,  5300.00, 'COMPLETED', '2024-06-25', 'Training angajați'),
    (3, 2,  7800.00, 'CANCELED',  '2024-07-05', 'Proiect anulat - buget insuficient'),
    (4, 5, 13500.00, 'COMPLETED', '2024-07-18', 'Upgrade sistem ERP'),
    (5, 1,  9900.00, 'COMPLETED', '2024-08-01', 'Audit securitate IT'),
    (6, 3,  2100.00, 'PENDING',   '2024-08-15', 'Mentenanță lunară'),
    (7, 2, 16400.00, 'COMPLETED', '2024-09-01', 'Soluție e-commerce completă');

-- ─────────────────────────────────────────────────────
-- VERIFICARE DATE INSERATE
-- ─────────────────────────────────────────────────────
SELECT 'Total clienți: '     || COUNT(*) AS info FROM clients;
SELECT 'Total manageri: '    || COUNT(*) AS info FROM managers;
SELECT 'Total tranzacții: '  || COUNT(*) AS info FROM transactions;

-- Raport rapid: Total vânzări finalizate
SELECT 'Total vânzări (COMPLETED): ' ||
       ROUND(SUM(amount), 2) || ' MDL' AS total_sales
FROM transactions
WHERE status = 'COMPLETED';

-- ─────────────────────────────────────────────────────
-- QUERY RAPORT 1: Clienți + Nr. Tranzacții
-- ─────────────────────────────────────────────────────
SELECT
    c.id_client,
    c.name            AS client,
    c.company,
    c.client_type,
    COUNT(t.id_transaction)                    AS nr_tranzactii,
    COALESCE(SUM(t.amount), 0)                 AS total_valoare
FROM clients c
LEFT JOIN transactions t ON c.id_client = t.id_client
GROUP BY c.id_client
ORDER BY nr_tranzactii DESC;

-- ─────────────────────────────────────────────────────
-- QUERY RAPORT 2: Vânzări pe Manager
-- ─────────────────────────────────────────────────────
SELECT
    m.id_manager,
    m.name            AS manager,
    m.department,
    COUNT(t.id_transaction)                                               AS nr_tranzactii,
    COALESCE(SUM(CASE WHEN t.status='COMPLETED' THEN t.amount END), 0)   AS total_vanzari
FROM managers m
LEFT JOIN transactions t ON m.id_manager = t.id_manager
GROUP BY m.id_manager
ORDER BY total_vanzari DESC;

-- ─────────────────────────────────────────────────────
-- QUERY RAPORT 3: Tranzacții după Status
-- ─────────────────────────────────────────────────────
SELECT
    t.id_transaction,
    c.name   AS client,
    m.name   AS manager,
    t.amount,
    t.status,
    t.transaction_date,
    t.description
FROM transactions t
JOIN clients  c ON t.id_client  = c.id_client
JOIN managers m ON t.id_manager = m.id_manager
WHERE t.status = 'COMPLETED'   -- înlocuiți cu 'PENDING' sau 'CANCELED'
ORDER BY t.transaction_date DESC;
