# ✈ SkyWing Airline Reservation & Management System

> **ACP Java Project** | JDK 17+ | Swing | MySQL (XAMPP) | MVC + DAO Architecture

---

## 👥 Team Members & Modules

| Member | Module | Responsibility |
|---|---|---|
| Amna Razzaq | Module 1 | Flight Scheduling & Staff Administration |
| Umme Aiman  | Module 2 | Passenger Registration & Booking Management |
| Third Member | Module 3 | Transaction Processing & Baggage Logistics |

---

## 📁 Project Structure

```
SkyWing_Airline_System/
├── src/
│   ├── db/
│   │   └── DBConnection.java          # Singleton DB connection (localhost:3306)
│   ├── models/
│   │   ├── Flight.java                # Module 1 model
│   │   ├── Staff.java                 # Module 1 model
│   │   ├── Passenger.java             # Module 2 model
│   │   ├── Booking.java               # Module 2 model (refs Flight)
│   │   ├── Baggage.java               # Module 3 model (refs Booking)
│   │   └── Payment.java               # Module 3 model (refs Booking)
│   ├── dao/
│   │   ├── FlightDAO.java / FlightDAOImpl.java
│   │   ├── StaffDAO.java  / StaffDAOImpl.java
│   │   ├── PassengerDAO.java / PassengerDAOImpl.java
│   │   ├── BookingDAO.java  / BookingDAOImpl.java
│   │   ├── BaggageDAO.java  / BaggageDAOImpl.java
│   │   └── PaymentDAO.java  / PaymentDAOImpl.java
│   ├── ui/
│   │   ├── LoginFrame.java            # Login screen
│   │   ├── MainDashboard.java         # Main window with sidebar
│   │   ├── FlightPanel.java           # Module 1 UI
│   │   ├── StaffPanel.java            # Module 1 UI
│   │   ├── PassengerPanel.java        # Module 2 UI
│   │   ├── BookingPanel.java          # Module 2 UI
│   │   ├── BaggagePanel.java          # Module 3 UI
│   │   └── PaymentPanel.java          # Module 3 UI
│   ├── utils/
│   │   ├── UIStyle.java               # Dark/Light theme engine
│   │   ├── InputValidator.java        # Field + CNIC + Phone validation
│   │   ├── SessionManager.java        # Login session tracking
│   │   ├── ErrorHandler.java          # Global SQL & UI error handling
│   └── Main.java                      # Entry point
├── database/
│   └── skywing_system.sql             # Schema + sample data
├── lib/
│   └── mysql-connector-j-8.x.x.jar   # Add manually (see Step 2)
└── README.md
```

---

## ⚙️ Prerequisites

| Requirement | Version |
|---|---|
| JDK | 17 or higher |
| XAMPP | Any recent (MySQL 5.7+ / MariaDB) |
| VS Code | Latest with Extension Pack for Java |
| MySQL Connector/J | 8.x (download separately) |

---

## 🚀 Setup Instructions

### Step 1 — Start XAMPP MySQL
1. Open XAMPP Control Panel.
2. Start **Apache** and **MySQL** services.
3. Confirm MySQL is listening on port **3306**.

### Step 2 — Import the Database
**Option A — phpMyAdmin (Recommended)**
1. Open browser → `http://localhost/phpmyadmin`
2. Click **Import** tab.
3. Choose file: `database/skywing_system.sql`
4. Click **Go**.

**Option B — MySQL CLI**
```bash
mysql -u root -p < database/skywing_system.sql
# (press Enter when prompted for password — it's blank)
```

### Step 3 — Download MySQL Connector/J
1. Visit: https://dev.mysql.com/downloads/connector/j/
2. Download **Platform Independent (ZIP)**.
3. Extract and copy `mysql-connector-j-X.X.X.jar` into the `lib/` folder.

### Step 4 — Configure VS Code

Install extension: **Extension Pack for Java** (Microsoft)

Add to `.vscode/settings.json`:
```json
{
  "java.project.sourcePaths": ["src"],
  "java.project.outputPath": "out",
  "java.project.referencedLibraries": ["lib/**/*.jar"]
}
```

### Step 5 — Compile & Run

**In VS Code:**
- Open the project folder.
- Open `src/Main.java`.
- Click **▶ Run** (top right) or press `F5`.

**From Terminal (Windows):**
```cmd
mkdir out
javac -cp "lib/*;src" -d out src/db/*.java src/models/*.java src/dao/*.java src/utils/*.java src/ui/*.java src/Main.java
java -cp "lib/*;out" Main
```

**From Terminal (Linux/Mac):**
```bash
mkdir -p out
javac -cp "lib/*:src" -d out src/db/*.java src/models/*.java src/dao/*.java src/utils/*.java src/ui/*.java src/Main.java
java -cp "lib/*:out" Main
```

---

## 🔐 Default Login Credentials

| Staff Code | Password | Role |
|---|---|---|
| `ADM001` | `admin123` | ADMIN (full access) |
| `PLT001` | `pilot123` | PILOT |
| `ATD001` | `staff123` | FLIGHT_ATTENDANT |

---

## 🎨 UI Theme Features

| Feature | Detail |
|---|---|
| Dark Mode (Default) | BG `#0F172A`, Sidebar `#1E293B`, Accent `#38BDF8` |
| Light Mode | BG `#F8FAFC`, Sidebar `#E2E8F0`, Accent `#0284C7` |
| Toggle | Login screen → 🌙/☀ button (top right) |
| Tables | Zebra-striped, no grid lines, selection highlight |
| Buttons | Rounded corners, hover colour animation |
| Dashboard | Stat cards with icons, quick-action buttons |

---

## 📋 Module Feature Summary

### Module 1 — Flight Scheduling & Staff Admin
- **Flights**: Add / View / Update / Delete / Search — origin, destination, schedule, seats, price, status
- **Staff**: Add / View / Update / Delete / Search — CNIC, role, department, salary, status

### Module 2 — Passenger Booking *(references Module 1)*
- **Passengers**: Add / View / Update / Delete / Search — CNIC duplicate check, phone validation
- **Bookings**: Add / View / Update / Delete / Search — seat duplicate check, auto fare calculation (17% tax), seat class multipliers

### Module 3 — Transaction & Baggage Logistics *(references Module 2)*
- **Baggage**: Add / View / Update / Delete / Search — auto-tag generation, overweight charge calculator (PKR 500/kg)
- **Payments**: Add / View / Update / Delete / Search — multi-method support, revenue tracking

---

## 🛡️ Validation Rules

| Field | Rule |
|---|---|
| CNIC | Exactly 13 numeric digits (no dashes) |
| Phone | Exactly 11 numeric digits |
| Seat Number | Format: row (1–50) + letter (A–F), e.g. `12A` |
| Email | Standard email regex (optional field) |
| Duplicate Seat | Blocked at DB + application level |
| Empty Fields | All mandatory fields checked before DB write |

---

## 🔧 Troubleshooting

| Issue | Fix |
|---|---|
| `Communications link failure` | Start XAMPP MySQL on port 3306 |
| `Unknown database skywing_system` | Import `database/skywing_system.sql` |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | Add `mysql-connector-j.jar` to `lib/` |
| Login fails with correct credentials | Confirm DB was imported; check `staff` table |
| Blank tables after login | Check DB connection; confirm foreign-key tables exist |

---

## 📐 Architecture

```
UI (Swing Panels)
    │
    ▼
DAO Interfaces (FlightDAO, StaffDAO, …)
    │
    ▼
DAO Implementations (SQL via PreparedStatement)
    │
    ▼
DBConnection.java (Singleton, localhost:3306, root, no password)
    │
    ▼
MySQL — skywing_system database
```

> **Strict MVC + DAO**: Zero SQL in UI classes. Zero Swing in DAO classes.

---

*SkyWing Airline System — ACP Java Project 2026*
