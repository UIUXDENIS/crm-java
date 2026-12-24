# DOCUMENTAȚIA PROIECTULUI CRM
## Sistem de Gestionare a Relațiilor cu Clienții

---

**Autor:** Stici Denis
**Specialitatea:** Informatică
**Lucrare:** Sarcina practică de instruire

---

## 1. DESCRIEREA GENERALĂ A PROIECTULUI

Aplicația CRM (Customer Relationship Management) este un sistem software complet realizat în Java cu interfață grafică JavaFX și bază de date SQLite. Scopul aplicației este gestionarea relațiilor cu clienții, evidența managerilor de vânzări și urmărirea tranzacțiilor comerciale.

Proiectul demonstrează aplicarea practică a conceptelor de Programare Orientată pe Obiecte (OOP), proiectarea bazelor de date relaționale, construirea interfețelor grafice moderne și exportul datelor.

---

## 2. SCHEMA BAZEI DE DATE

### Diagrama Relațională

```
┌──────────────────┐         ┌──────────────────────┐         ┌──────────────────┐
│     clients      │         │     transactions      │         │    managers      │
├──────────────────┤         ├──────────────────────┤         ├──────────────────┤
│ id_client (PK)   │◄────────│ id_client  (FK)       │────────►│ id_manager (PK)  │
│ name             │  1   N  │ id_manager (FK)       │  N   1  │ name             │
│ phone            │         │ id_transaction (PK)   │         │ phone            │
│ email            │         │ amount                │         │ email            │
│ company          │         │ status                │         │ department       │
│ client_type      │         │ transaction_date      │         └──────────────────┘
│ created_at       │         │ description           │
└──────────────────┘         └──────────────────────┘
```

### Relații:
- Un **Client** poate avea mai multe **Tranzacții** (relație 1:N)
- Un **Manager** poate gestiona mai multe **Tranzacții** (relație 1:N)
- O **Tranzacție** aparține unui singur Client și unui singur Manager

---

## 3. STRUCTURA PROIECTULUI

```
CRM_Project/
├── pom.xml                          ← Configurare Maven
├── docs/
│   ├── schema_database.sql          ← Script SQL complet
│   └── documentatie.md              ← Această documentație
└── src/
    └── main/
        ├── java/
        │   ├── module-info.java
        │   └── crm/
        │       ├── Main.java                          ← Punctul de intrare
        │       ├── database/
        │       │   └── DatabaseConnection.java        ← Singleton conexiune SQLite
        │       ├── models/
        │       │   ├── Person.java                    ← Clasă abstractă (OOP)
        │       │   ├── Client.java                    ← extends Person
        │       │   ├── Manager.java                   ← extends Person
        │       │   ├── Transaction.java               ← Model tranzacție
        │       │   ├── ClientType.java                ← Enum tip client
        │       │   └── TransactionStatus.java         ← Enum status tranzacție
        │       ├── dao/
        │       │   ├── ClientDAO.java                 ← CRUD clienți
        │       │   ├── ManagerDAO.java                ← CRUD manageri
        │       │   └── TransactionDAO.java            ← CRUD tranzacții + filtre
        │       ├── services/
        │       │   ├── Exportable.java                ← Interfață OOP
        │       │   ├── ReportService.java             ← Generare rapoarte
        │       │   └── ExportService.java             ← Export CSV/TXT
        │       ├── controllers/
        │       │   ├── MainController.java            ← Navigare sidebar
        │       │   ├── DashboardController.java       ← Dashboard statistici
        │       │   ├── ClientController.java          ← CRUD interfață clienți
        │       │   ├── ManagerController.java         ← CRUD interfață manageri
        │       │   ├── TransactionController.java     ← CRUD interfață tranzacții
        │       │   └── ReportController.java          ← Rapoarte și export
        │       └── utils/
        │           └── ValidationUtils.java           ← Validări input
        └── resources/
            ├── fxml/
            │   ├── main.fxml                          ← Fereastra principală
            │   ├── dashboard.fxml                     ← Dashboard
            │   ├── clients.fxml                       ← Pagina Clienți
            │   ├── managers.fxml                      ← Pagina Manageri
            │   ├── transactions.fxml                  ← Pagina Tranzacții
            │   ├── reports.fxml                       ← Rapoarte & Export
            │   └── about.fxml                         ← Despre aplicație
            └── css/
                └── style.css                          ← Stilizare modernă
```

---

## 4. CONCEPTE OOP IMPLEMENTATE

### 4.1 Moștenire (Inheritance)

Clasa abstractă `Person` definește atributele comune. `Client` și `Manager` extind `Person`:

```java
// Clasa de bază abstractă
public abstract class Person {
    protected int id;
    protected String name;
    protected String phone;
    protected String email;
    public abstract String getRole();  // metodă abstractă
}

// Client moștenește Person
public class Client extends Person {
    private String company;
    private ClientType clientType;
    @Override
    public String getRole() { return "Client"; }
}

// Manager moștenește Person
public class Manager extends Person {
    private String department;
    @Override
    public String getRole() { return "Manager"; }
}
```

### 4.2 Polimorfism

Metoda abstractă `getRole()` este redefinită în fiecare subclasă:

```java
Person p1 = new Client(...);
Person p2 = new Manager(...);
System.out.println(p1.getRole()); // "Client"
System.out.println(p2.getRole()); // "Manager"
```

### 4.3 Interfețe

Interfața `Exportable` definește contractul de export:

```java
public interface Exportable {
    void exportToCSV(String filePath) throws Exception;
}

public class ExportService implements Exportable {
    @Override
    public void exportToCSV(String filePath) throws Exception {
        exportClientsToCSV(filePath);
    }
}
```

### 4.4 Enum-uri

```java
public enum ClientType { REGULAR, PREMIUM, VIP }
public enum TransactionStatus { PENDING, COMPLETED, CANCELED }
```

### 4.5 Colecții

```java
List<Client>      clients      = clientDAO.getAllClients();
List<Manager>     managers     = managerDAO.getAllManagers();
List<Transaction> transactions = transactionDAO.getAllTransactions();
```

### 4.6 Pattern Singleton (DatabaseConnection)

```java
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private DatabaseConnection() { /* inițializare */ }
    public static DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }
}
```

---

## 5. OPERAȚII CRUD

### Clienți (ClientDAO)
| Operație | Metodă                          | SQL                                         |
|----------|---------------------------------|---------------------------------------------|
| Create   | `addClient(Client c)`           | `INSERT INTO clients (...) VALUES (...)`    |
| Read     | `getAllClients()`                | `SELECT * FROM clients ORDER BY name`       |
| Read     | `getClientById(int id)`         | `SELECT * FROM clients WHERE id_client = ?` |
| Update   | `updateClient(Client c)`        | `UPDATE clients SET ... WHERE id_client=?`  |
| Delete   | `deleteClient(int id)`          | `DELETE FROM clients WHERE id_client = ?`   |

### Manageri (ManagerDAO)
| Operație | Metodă                          | SQL                                          |
|----------|---------------------------------|----------------------------------------------|
| Create   | `addManager(Manager m)`         | `INSERT INTO managers (...) VALUES (...)`    |
| Read     | `getAllManagers()`               | `SELECT * FROM managers ORDER BY name`       |
| Update   | `updateManager(Manager m)`      | `UPDATE managers SET ... WHERE id_manager=?` |
| Delete   | `deleteManager(int id)`         | `DELETE FROM managers WHERE id_manager = ?`  |

### Tranzacții (TransactionDAO)
| Operație | Metodă                                    | Descriere                              |
|----------|-------------------------------------------|----------------------------------------|
| Create   | `addTransaction(Transaction t)`           | Inserare tranzacție nouă               |
| Read     | `getAllTransactions()`                    | Toate tranzacțiile cu JOIN             |
| Update   | `updateTransaction(Transaction t)`        | Actualizare tranzacție                 |
| Delete   | `deleteTransaction(int id)`               | Ștergere tranzacție                    |
| Filter   | `filterByStatus(TransactionStatus s)`     | Filtrare după status                   |
| Filter   | `filterByManager(int managerId)`          | Filtrare după manager                  |
| Filter   | `filterByDateRange(LocalDate, LocalDate)` | Filtrare după interval de dată         |
| Filter   | `filterByAmountRange(double, double)`     | Filtrare după sumă min/max             |

---

## 6. CĂUTARE ȘI FILTRARE

### Clienți
- **Căutare după nume:** `searchByName(String name)` — `LIKE '%name%'`
- **Căutare după telefon:** `searchByPhone(String phone)` — `LIKE '%phone%'`
- **Filtrare după tip:** `filterByType(ClientType type)` — `WHERE client_type = ?`

### Tranzacții
- **Filtrare după status:** `filterByStatus(TransactionStatus)`
- **Filtrare după manager:** `filterByManager(int managerId)`
- **Filtrare după dată:** `filterByDateRange(LocalDate from, LocalDate to)`
- **Filtrare după sumă:** `filterByAmountRange(double min, double max)`

---

## 7. RAPOARTE

### Raportul 1: Clienți și Tranzacțiile Lor
Afișează lista completă a clienților cu numărul de tranzacții și valoarea totală a acestora. Folosește un `LEFT JOIN` pentru a include și clienții fără tranzacții.

**SQL:**
```sql
SELECT c.id_client, c.name, c.company, c.client_type,
       COUNT(t.id_transaction) AS nr_transactions,
       COALESCE(SUM(t.amount), 0) AS total_value
FROM clients c
LEFT JOIN transactions t ON c.id_client = t.id_client
GROUP BY c.id_client
ORDER BY nr_transactions DESC;
```

### Raportul 2: Total Vânzări pe Manager
Afișează performanța fiecărui manager: numărul de tranzacții gestionate și totalul vânzărilor finalizate.

**SQL:**
```sql
SELECT m.name, m.department,
       COUNT(t.id_transaction) AS nr_transactions,
       SUM(CASE WHEN t.status='COMPLETED' THEN t.amount ELSE 0 END) AS total_sales
FROM managers m
LEFT JOIN transactions t ON m.id_manager = t.id_manager
GROUP BY m.id_manager
ORDER BY total_sales DESC;
```

### Raportul 3: Tranzacții Filtrate după Status
Afișează tranzacțiile pentru statusul selectat (COMPLETED / PENDING / CANCELED) cu informații despre client și manager.

### Rapoarte Opționale
- **Top 5 Clienți** după valoarea totală a tranzacțiilor finalizate
- **Vânzări Lunare** — grupate pe lună (ultimele 12 luni)
- **Statistici Dashboard** — total clienți, manageri, tranzacții, vânzări

---

## 8. EXPORT DATE

### Export CSV (clienți, manageri, tranzacții)
- Fișierele CSV conțin antete clare pe primul rând
- Valorile cu virgulă sunt protejate cu ghilimele
- Encodare UTF-8 cu BOM (compatibil Microsoft Excel)
- Exemple: `clients.csv`, `managers.csv`, `transactions.csv`

**Format clients.csv:**
```
ID,Nume,Telefon,Email,Companie,Tip Client,Data Înregistrării
1,"Ion Popescu","069123456","ion.popescu@example.com","TechSoft SRL","VIP","2024-01-15"
```

### Export TXT (rapoarte)
- Fișierul `reports.txt` conține toate cele 3 rapoarte formatate tabular
- Include statistici generale, Top 5 clienți și vânzări lunare
- Antet cu data/ora generării și datele autorului

### Export Complet
Butonul **"Exportă Tot"** salvează simultan toate 4 fișiere în dosarul selectat.

---

## 9. VALIDARE ȘI TRATAREA ERORILOR

### Validări implementate (ValidationUtils)

| Câmp       | Regulă                                         |
|------------|------------------------------------------------|
| Nume       | Nu poate fi gol (isNotEmpty)                   |
| Telefon    | 9-15 cifre, poate conține +, spații, liniuțe   |
| Email      | Trebuie să conțină @ și domeniu valid          |
| Sumă       | Trebuie să fie un număr pozitiv > 0            |
| Client/Mgr | Trebuie selectați înainte de salvare           |
| Status     | Ales din enum TransactionStatus               |

### Tratarea excepțiilor
- `ClassNotFoundException` — dacă driver-ul SQLite lipsește
- `SQLException` — erori la interacțiunea cu baza de date
- `IOException` — erori la crearea/scrierea fișierelor de export
- `NumberFormatException` — sume introduse greșit

---

## 10. INTERFAȚA GRAFICĂ JAVAFX

### Structura interfeței
```
┌───────────────────────────────────────────────────────────────┐
│  SIDEBAR (stânga)    │         ZONA DE CONȚINUT               │
│  ──────────────────  │  ─────────────────────────────────────  │
│  ⚡ CRM System       │                                        │
│  Stici Denis  │  [Conținut dinamic încărcat prin FXML]  │
│                      │                                        │
│  🏠 Dashboard        │                                        │
│  👥 Clienți          │                                        │
│  👤 Manageri         │                                        │
│  💳 Tranzacții       │                                        │
│  📊 Rapoarte         │                                        │
│  ℹ️  Despre          │                                        │
└───────────────────────────────────────────────────────────────┘
```

### Secțiunile aplicației

| Secțiune       | Funcționalitate                                                    |
|----------------|--------------------------------------------------------------------|
| **Dashboard**  | Carduri statistici: clienți, manageri, tranzacții, total vânzări  |
| **Clienți**    | Formular CRUD + tabel cu căutare și filtrare după tip              |
| **Manageri**   | Formular CRUD + tabel cu căutare și filtrare după departament      |
| **Tranzacții** | Formular CRUD + filtre multiple + culori pe status                |
| **Rapoarte**   | 5 tab-uri: Raport1, Raport2, Raport3, Sumar, Export               |
| **Despre**     | Informații despre proiect și autor                                |

---

## 11. INSTRUCȚIUNI DE RULARE

### Cerințe de sistem
- Java JDK 17 sau mai nou
- Maven 3.8+ (opțional dacă folosiți IDE)
- IntelliJ IDEA / Eclipse / NetBeans

### Pasul 1: Clonați / Deschideți proiectul
```bash
# Deschideți dosarul proiectului
cd CRM_Project
```

### Pasul 2: Compilare cu Maven
```bash
mvn clean compile
```

### Pasul 3: Rulare cu Maven
```bash
mvn javafx:run
```

### SAU: Rulare din IntelliJ IDEA
1. Deschideți proiectul: **File → Open → CRM_Project**
2. Maven va descărca automat dependențele (JavaFX + SQLite)
3. Navigați la `crm/Main.java`
4. Click dreapta → **Run 'Main'**

### Pasul 4: Prima rulare
- La prima pornire, baza de date `crm_database.db` va fi creată automat
- Sunt inserate 8 clienți, 5 manageri și 15 tranzacții de test
- Fișierul bazei de date se creează în directorul de lucru al aplicației

### Creare JAR executabil
```bash
mvn clean package
java -jar target/CRM-System-1.0.jar
```

---

## 12. DATE DE TEST INCLUSE

### Clienți (8 înregistrări)
| Nume            | Companie        | Tip     |
|-----------------|-----------------|---------|
| Ion Popescu     | TechSoft SRL    | VIP     |
| Maria Ionescu   | BizGroup SA     | PREMIUM |
| Andrei Lupu     | StartupMD       | REGULAR |
| Elena Dobre     | Dobre & Co      | VIP     |
| Vasile Marin    | Marin Trade     | PREMIUM |
| Cristina Pavel  | WebDesign Pro   | REGULAR |
| Dumitru Radu    | NetService SRL  | VIP     |
| Alina Stoica    | ShopOnline MD   | PREMIUM |

### Manageri (5 înregistrări)
| Nume              | Departament    |
|-------------------|----------------|
| Alexandru Grigore | Vânzări        |
| Natalia Ciobanu   | Marketing      |
| Bogdan Lazăr      | Suport Clienți |
| Tatiana Rusu      | Vânzări        |
| Mihai Balan       | Tehnic         |

### Tranzacții (15 înregistrări)
- 9 tranzacții **COMPLETED** (Finalizate)
- 4 tranzacții **PENDING** (În așteptare)
- 2 tranzacții **CANCELED** (Anulate)
- Valori între 2.100 MDL și 22.000 MDL

---

## 13. CONCLUZIE

Această lucrare practică a demonstrat implementarea unui sistem CRM complet în Java, utilizând tehnologiile JavaFX și SQLite. Proiectul acoperă toate aspectele unui sistem informatic modern:

**Din perspectiva OOP:**
- Ierarhia de clase `Person → Client / Manager` demonstrează moștenirea
- Metoda abstractă `getRole()` demonstrează polimorfismul
- Interfața `Exportable` demonstrează contractele OOP
- Enum-urile `ClientType` și `TransactionStatus` asigură tip-safety
- Colecțiile `List<T>` sunt utilizate extensiv pentru gestionarea datelor

**Din perspectiva bazelor de date:**
- Schema cu 3 tabele relaționate prin chei externe
- Operații CRUD complete cu PreparedStatement (securitate SQL Injection)
- Interogări complexe cu JOIN, GROUP BY, HAVING, ORDER BY

**Din perspectiva interfeței grafice:**
- Navigare modernă cu sidebar
- TableView cu filtrare dinamică și culori contextuale
- Formulare cu validare completă a datelor
- Export în CSV și TXT

Proiectul este structurat, documentat și gata pentru evaluare.

---

**Realizat de:** Stici Denis
**An:** 2024
