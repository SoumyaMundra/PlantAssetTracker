# 🏭 Plant Asset Tracker

A Java EE Dynamic Web Application built for the Manufacturing domain 
to monitor factory equipment, track maintenance schedules, and 
identify at-risk machinery in real time.

---

## 📌 Problem Statement

Factory managers need a centralized system to monitor equipment 
health. This application allows admin users to add machinery records, 
update maintenance dates, view equipment status on a live dashboard, 
and get automatic alerts for machines whose maintenance is overdue 
or due within 7 days.

---

## ⚙️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | HTML5, CSS3, JSP |
| Backend | Java Servlets (MVC) |
| Database | MySQL 8 |
| Server | Apache Tomcat 9 |
| Connectivity | JDBC |
| IDE | Eclipse IDE for Enterprise Java |

---

## 🗂️ Project Structure
```
PlantAssetTracker/
├── src/
│   └── ac.com.in/
│       ├── Machine.java
│       ├── DBConnection.java
│       ├── MachineDAO.java
│       ├── LoginServlet.java
│       ├── DashboardServlet.java
│       ├── AddMachineServlet.java
│       └── UpdateMaintenanceServlet.java
│
└── WebContent/
    ├── index.html
    ├── css/
    │   └── style.css
    ├── jsp/
    │   ├── login.jsp
    │   ├── dashboard.jsp
    │   ├── addMachine.jsp
    │   └── updateMaintenance.jsp
    └── WEB-INF/
        ├── web.xml
        └── lib/
            └── mysql-connector-j-8.x.xx.jar
```

---

## ✨ Features

- 🔐 Session-based admin authentication with Remember Me cookie
- 📊 Live dashboard showing all machinery records
- ⚠️ Auto-detection of At-Risk machines
  (next maintenance due within 7 days or overdue)
- ➕ Add new machinery records
- ✏️ Update maintenance dates and equipment status
- 🚪 Secure logout with session invalidation
- 🎨 Responsive UI with professional dark sidebar layout

---

## 🗄️ Database Schema
```sql
-- Two tables
admin_users  → stores admin credentials
machinery    → stores all equipment records

-- machinery columns
id, machine_name, status,
last_maintenance_date, next_maintenance_date
```

---

## 🏗️ Architecture

Follows strict MVC pattern:
```
Model      → Machine.java, MachineDAO.java
View       → JSP pages + CSS
Controller → Java Servlets
```

---

## 🚀 How to Run

1. Clone this repository
2. Import as Dynamic Web Project in Eclipse
3. Add Apache Tomcat 9 as server runtime
4. Add mysql-connector-j JAR to WEB-INF/lib
5. Run plant_asset_tracker.sql in MySQL Workbench
6. Update DBConnection.java with your MySQL password
7. Run on Tomcat server
8. Open browser at:

## 📚 Key Concepts Demonstrated

- Servlet Lifecycle (init, doGet, doPost, destroy)
- HttpSession for login state management
- Cookie handling for Remember Me feature
- JDBC with PreparedStatement (SQL injection safe)
- try-with-resources for connection management
- DAO pattern for clean data access layer
- Forward vs Redirect in MVC flow
- Session guard on all protected pages

---

## 👨‍💻 Author

Developed as part of Java EE Web Development coursework.
Domain: Manufacturing | Project: Plant Asset Tracker
```
