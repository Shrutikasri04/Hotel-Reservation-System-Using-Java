# 🏨 Grand Vista Hotel — Reservation System
## Java JDBC + MySQL

A complete Hotel Reservation System with full JDBC connectivity.

---

## 📁 Project Structure

```
hotel-reservation/
├── sql/
│   └── schema.sql              ← Run this first in MySQL
├── src/main/java/com/hotel/
│   ├── util/
│   │   └── DBConnection.java   ← JDBC Singleton connection
│   ├── model/
│   │   ├── Room.java
│   │   ├── Guest.java
│   │   └── Reservation.java
│   ├── dao/
│   │   ├── RoomDAO.java        ← CRUD for rooms
│   │   ├── GuestDAO.java       ← CRUD for guests
│   │   └── ReservationDAO.java ← CRUD + transactions
│   ├── service/
│   │   └── ReservationService.java ← Business logic
│   └── HotelApp.java           ← Console runner
├── webapp/
│   └── index.html              ← Interactive UI dashboard
└── pom.xml                     ← Maven build file
```

---

## ⚙️ Setup Instructions

### 1. Prerequisites
- Java 17+
- MySQL 8.0+
- Maven 3.8+

### 2. Database Setup
```sql
mysql -u root -p < sql/schema.sql
```

### 3. Configure DB Password
Edit `src/main/java/com/hotel/util/DBConnection.java`:
```java
private static final String PASSWORD = "your_mysql_password";
```

### 4. Build
```bash
mvn clean package
```

### 5. Run Console App
```bash
java -jar target/hotel-reservation-system-1.0.0-jar-with-dependencies.jar
```

### 6. Open UI Dashboard
Open `webapp/index.html` in any browser for the interactive UI.

---

## 🔑 Key JDBC Features Used

| Feature | Where Used |
|---|---|
| `DriverManager.getConnection()` | `DBConnection.java` |
| `PreparedStatement` | All DAOs — prevents SQL injection |
| `Statement.RETURN_GENERATED_KEYS` | Insert operations |
| `conn.setAutoCommit(false)` | `ReservationDAO.createReservation()` |
| `conn.commit()` / `conn.rollback()` | Transaction management |
| `ResultSet` mapping | All `mapRow()` methods |
| `Date.valueOf(LocalDate)` | Date conversions |

---

## 📋 Features

- ✅ Room management (CRUD + availability)
- ✅ Guest registration and search
- ✅ Booking with double-booking prevention (transactions)
- ✅ Check-in / Check-out workflow
- ✅ Reservation cancellation
- ✅ Revenue reporting
- ✅ Today's check-ins
- ✅ Interactive web UI dashboard
