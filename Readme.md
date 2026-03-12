AgroChain/
│
├── Database/
│   └── agro.db (SQLite database file)
│
├── lib/
│   └── sqlite-jdbc-3.42.0.0.jar
│
├── src/
│   ├── Main.java
│   │
│   ├── models/
│   │   ├── User.java
│   │   ├── Farmer.java
│   │   └── Buyer.java
│   │
│   ├── interfaces/
│   │   └── Loginable.java
│   │
│   ├── dao/
│   │   └── DatabaseConnection.java
│   │
│   ├── services/
│   │   ├── FarmerService.java
│   │   └── BuyerService.java
│   │
│   └── exceptions/
│       └── InvalidQuantityException.java
│
└── README.txt


<!-- Execution Command -->
javac -d out -cp "lib/sqlite-jdbc-3.51.0.0.jar" src/main/agrichain/**/*.java

java -cp "out:lib/sqlite-jdbc-3.51.0.0.jar" main.agrichain.Main