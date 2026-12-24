# CRM System

Aplicație desktop pentru evidența clienților, managerilor și tranzacțiilor, scrisă în Java cu JavaFX și SQLite. Proiect de practică.

![Lista de tranzacții din CRM System, cu filtre și status](captura-tranzactii.png)

## Ce poți face

- Adaugi, modifici, ștergi și cauți clienți, manageri și tranzacții.
- Filtrezi tranzacțiile după status, manager, perioadă și sumă.
- Vezi rapoarte: tranzacții pe client, vânzări pe manager, tranzacții după status, top 5 clienți și vânzări lunare.
- Exporți datele în CSV și rapoartele în TXT.

| Dashboard | Clienți |
|---|---|
| ![Dashboard cu totaluri](captura-dashboard.png) | ![Lista de clienți și formularul de editare](captura-clienti.png) |

## Pornire

Ai nevoie de JDK 17 sau mai nou și de Maven 3.8 sau mai nou.

```bash
mvn javafx:run
```

În IntelliJ IDEA: **File → Open**, alege folderul, apoi rulează `mvn javafx:run` din panoul Maven.

La prima pornire se creează baza de date `crm_database.db`, cu date demonstrative. Persoanele, firmele și datele de contact sunt fictive.

## Structură

| Folder | Conținut |
|---|---|
| `src/main/java/crm/models` | `Person` (clasă abstractă), `Client`, `Manager`, `Transaction` și enum-urile |
| `src/main/java/crm/dao` | Accesul la date, câte o clasă pentru fiecare tabel |
| `src/main/java/crm/services` | Rapoarte și export |
| `src/main/java/crm/controllers` | Logica ecranelor |
| `src/main/resources` | Interfața FXML și stilurile CSS |
| `docs` | Documentația și schema bazei de date |

## Autor

Denis Stici
