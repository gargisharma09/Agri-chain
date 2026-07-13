AgriChain  Farmer-Buyer Marketplace (Java + SQLite)

A console-based marketplace application that connects farmers directly to buyers, cutting out
intermediaries. Farmers list crops with quantity and price; buyers browse listings, purchase
crops, and view their purchase history. Built to practice core object-oriented design in Java
alongside a real persistence layer (SQLite via JDBC).

Agricultural supply chains in many regions rely on multiple middlemen between farmer and buyer,
which eats into farmer margins and adds friction for buyers. AgriChain is a small simulation of a
direct-trade platform  the domain gave me a good excuse to model two distinct user roles with
shared behavior (login/logout) but different permissions and workflows, backed by a real database
instead of in-memory data.

Features


Two user roles  Farmer and Buyer   each with their own registration, login, and menu
Farmers can: add crops, view their own listings, update stock, delete listings
Buyers can: browse all available crops across farmers, purchase crops, view purchase history
Transactional purchases  stock is checked and decremented inside a DB transaction, with
rollback on failure (e.g. insufficient stock)
Persistent purchase log   completed purchases are also written to a flat file (purchases.txt)
as a secondary record, in addition to the SQLite tables


Architecture

The codebase is layered to separate concerns:

Layer          Package                          Responsibility
Entry point    main.agrichain                  Main.java— top-level menu loop, routes to Farmer/Buyer portals 
Models         main.agrichain.models           User (abstract base), Farmer and Buyer (extend User)
Interfaces     main.agrichain.interfaces       Loginable — contract for login/logout behavior
Services       main.agrichain.services         FarmerService, BuyerService — business logic, menu handling, SQL queries per role
Data access    main.agrichain.daoDatabase      Connection — singleton JDBC connection + schema creation
Exceptions     main.agrichain.exceptions       InvalidQuantityException — custom checked exception for invalid stock/quantity input
Utilities      main.agrichain.utils            FileHandling — writes/reads the flat-file purchase log


OOP concepts demonstrated:

Abstraction & inheritance — User is an abstract class; Farmer and Buyer extend it and
implement displayMenu() differently
Interfaces — Loginable defines a login/logout contract implemented across user types
Polymorphism — displayMenu() and login() behave differently depending on the concrete
subclass calling them
Custom exceptions — InvalidQuantityException enforces domain rules (no zero/negative
quantities, no overselling stock) instead of relying on generic exceptions
Transactions — BuyerService.buyCrop() wraps the stock check + update in a manual
commit/rollback block to keep the database consistent if a purchase fails partway through


Project structure

agri-chain-java/
├── Database/
│   └── agro.db                          # SQLite database (auto-created on first run)
├── lib/
│   └── sqlite-jdbc-3.51.0.0.jar         # SQLite JDBC driver
├── src/main/agrichain/
│   ├── Main.java                        # Application entry point
│   ├── dao/
│   │   └── DatabaseConnection.java      # Singleton DB connection + table creation
│   ├── exceptions/
│   │   └── InvalidQuantityException.java
│   ├── interfaces/
│   │   └── Loginable.java
│   ├── models/
│   │   ├── User.java                    # Abstract base class
│   │   ├── Farmer.java
│   │   └── Buyer.java
│   ├── services/
│   │   ├── FarmerService.java
│   │   └── BuyerService.java
│   └── utils/
│       └── FileHandling.java            # Flat-file purchase log
└── purchases.txt                        # Generated at runtime — not meant to be committed


Getting started

Prerequisites:
JDK 11 or later
The SQLite JDBC driver is already included in lib/

Build:
javac -d out -cp "lib/sqlite-jdbc-3.51.0.0.jar" $(find src -name "*.java")

Run:
java -cp "out:lib/sqlite-jdbc-3.51.0.0.jar" main.agrichain.Main

On first run, AgriChain creates the Database/ directory and the users and crops tables
automatically  no manual schema setup needed.

AGRO CHAIN MANAGEMENT SYSTEM

Main Menu:
1. Farmer Login/Register
2. Buyer Login/Register
3. Exit
Enter your choice: 
Readme · MD
# AgriChain — Farmer-Buyer Marketplace (Java + SQLite)
 
A console-based marketplace application that connects farmers directly to buyers, cutting out
intermediaries. Farmers list crops with quantity and price; buyers browse listings, purchase
crops, and view their purchase history. Built to practice core object-oriented design in Java
alongside a real persistence layer (SQLite via JDBC).
 
## Why this project
 
Agricultural supply chains in many regions rely on multiple middlemen between farmer and buyer,
which eats into farmer margins and adds friction for buyers. AgriChain is a small simulation of a
direct-trade platform — the domain gave me a good excuse to model two distinct user roles with
shared behavior (login/logout) but different permissions and workflows, backed by a real database
instead of in-memory data.
 
## Features
 
- **Two user roles** — Farmer and Buyer — each with their own registration, login, and menu
- **Farmers can**: add crops, view their own listings, update stock, delete listings
- **Buyers can**: browse all available crops across farmers, purchase crops, view purchase history
- **Transactional purchases** — stock is checked and decremented inside a DB transaction, with
  rollback on failure (e.g. insufficient stock)
- **Persistent purchase log** — completed purchases are also written to a flat file (`purchases.txt`)
  as a secondary record, in addition to the SQLite tables
## Architecture
 
The codebase is layered to separate concerns:
 
| Layer | Package | Responsibility |
|---|---|---|
| Entry point | `main.agrichain` | `Main.java` — top-level menu loop, routes to Farmer/Buyer portals |
| Models | `main.agrichain.models` | `User` (abstract base), `Farmer` and `Buyer` (extend `User`) |
| Interfaces | `main.agrichain.interfaces` | `Loginable` — contract for login/logout behavior |
| Services | `main.agrichain.services` | `FarmerService`, `BuyerService` — business logic, menu handling, SQL queries per role |
| Data access | `main.agrichain.dao` | `DatabaseConnection` — singleton JDBC connection + schema creation |
| Exceptions | `main.agrichain.exceptions` | `InvalidQuantityException` — custom checked exception for invalid stock/quantity input |
| Utilities | `main.agrichain.utils` | `FileHandling` — writes/reads the flat-file purchase log |
 
**OOP concepts demonstrated:**
- **Abstraction & inheritance** — `User` is an abstract class; `Farmer` and `Buyer` extend it and
  implement `displayMenu()` differently
- **Interfaces** — `Loginable` defines a login/logout contract implemented across user types
- **Polymorphism** — `displayMenu()` and `login()` behave differently depending on the concrete
  subclass calling them
- **Custom exceptions** — `InvalidQuantityException` enforces domain rules (no zero/negative
  quantities, no overselling stock) instead of relying on generic exceptions
- **Transactions** — `BuyerService.buyCrop()` wraps the stock check + update in a manual
  commit/rollback block to keep the database consistent if a purchase fails partway through
> **Note on the DAO layer:** `DatabaseConnection` currently owns the connection and schema setup;
> the service classes execute their own SQL rather than going through dedicated per-entity DAO
> classes. A cleaner next iteration would extract `UserDao` / `CropDao` classes so services depend
> only on DAO interfaces, not raw JDBC calls — see Roadmap below.
 
## Project structure
 
```
agri-chain-java/
├── Database/
│   └── agro.db                          # SQLite database (auto-created on first run)
├── lib/
│   └── sqlite-jdbc-3.51.0.0.jar         # SQLite JDBC driver
├── src/main/agrichain/
│   ├── Main.java                        # Application entry point
│   ├── dao/
│   │   └── DatabaseConnection.java      # Singleton DB connection + table creation
│   ├── exceptions/
│   │   └── InvalidQuantityException.java
│   ├── interfaces/
│   │   └── Loginable.java
│   ├── models/
│   │   ├── User.java                    # Abstract base class
│   │   ├── Farmer.java
│   │   └── Buyer.java
│   ├── services/
│   │   ├── FarmerService.java
│   │   └── BuyerService.java
│   └── utils/
│       └── FileHandling.java            # Flat-file purchase log
└── purchases.txt                        # Generated at runtime — not meant to be committed
```
 
## Getting started
 
### Prerequisites
- JDK 11 or later
- The SQLite JDBC driver is already included in `lib/`
### Build
 
```bash
javac -d out -cp "lib/sqlite-jdbc-3.51.0.0.jar" $(find src -name "*.java")
```
 
### Run
 
```bash
java -cp "out:lib/sqlite-jdbc-3.51.0.0.jar" main.agrichain.Main
```
 
On first run, AgriChain creates the `Database/` directory and the `users` and `crops` tables
automatically — no manual schema setup needed.
 
### Example session
 
```
 AGRI CHAIN MANAGEMENT SYSTEM
 
Main Menu:
1. Farmer Login/Register
2. Buyer Login/Register
3. Exit
Enter your choice: 1
 
Farmer Portal:
1. Login
2. Register
Enter choice: 2
Enter username: ramesh
Enter password: ****
Enter location: Nashik
Farmer registered successfully!


Farmer Portal:
1. Login
2. Register
Enter choice: 2
Enter username: ramesh
Enter password: ****
Enter location: Nashik
Farmer registered successfully!
