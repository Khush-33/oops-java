# IPLAuctionSystemOOP

This project simulates an IPL auction system using OOP principles.

Project structure:

```
IPLAuctionSystemOOP/
├── config.properties
├── lib/
│   └── mysql-connector-j-8.0.33.jar  # add manually if needed
├── src/
│   └── com/ipl/auction/
│       ├── exception/
│       ├── model/
│       ├── persistence/
│       ├── service/
│       └── util/
├── docs/
└── README.md
```

How to run (basic):

1. Ensure `src` is on your Java source path.
2. Add any external JARs from `lib/` to the classpath.
3. Compile:

```powershell
javac -d bin src\com\ipl\auction\**\*.java
```

4. Run:

```powershell
java -cp bin com.ipl.auction.AuctionApp
```


Notes:
- Database connection is stubbed. Update `config.properties` and `DatabaseUtil` for real DB access.
- Add real implementations for service and DAO classes as you build features.
