# 🎬 CineManage – Content Creator Management System

![Java](https://img.shields.io/badge/Java-25-orange)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![Java Swing](https://img.shields.io/badge/GUI-Java%20Swing-purple)
![JDBC](https://img.shields.io/badge/Database-JDBC-green)
![Platform](https://img.shields.io/badge/Platform-Windows-blue)
![Status](https://img.shields.io/badge/Status-Working-brightgreen)

## 📖 Overview

**CineManage** is a Java-based desktop application designed for freelance video editors, cinematographers and content creators to manage their creative businesses efficiently.

It integrates client management, shoot scheduling, project tracking, payment management, invoice generation and revenue analytics into a single workspace.

This project combines my interest in software development with my passion for cinematography and content creation.

---

## 🖥️ Application Screenshots

### 📊 Dashboard

Live business statistics, revenue analytics, pending payments and upcoming shoots.

![Dashboard](images/dashboard.png)

### 👥 Client Management

Manage client information with Create, Read, Update, Delete and Search operations.

![Client Management](images/clients.png)

### 📸 Shoot Management

Schedule shoots and manage dates, locations, client assignments and shoot status.

![Shoot Management](images/shoots.png)

### 📁 Project Management

Track project deadlines, editing status and agreed project fees.

![Project Management](images/projects.png)

### 💰 Payment Management

Manage payment transactions, received amounts and pending dues.

![Payment Management](images/payments.png)

### 🧾 Invoice Management

Generate service invoices, export PDF documents and maintain invoice records.

![Invoice Management](images/invoices.png)

---

## ✨ Key Features

| Module | Features |
|--------|----------|
| Dashboard | Live statistics, revenue chart and upcoming shoots |
| Clients | Add, update, delete and search client records |
| Shoots | Date, time, location and shoot status management |
| Projects | Project deadlines, status and agreed fees |
| Payments | Payment history, installments and pending dues |
| Invoices | Invoice generation, PDF export and printing |
| Database | Permanent MySQL data storage |
| Security | Environment-based credentials and prepared statements |

---

## 🛠️ Technology Stack

| Technology | Purpose |
|------------|---------|
| Java 21+ | Core application development |
| Java Swing | Graphical user interface |
| Java AWT | Layouts and graphics |
| JDBC | Database connectivity |
| MySQL | Relational database |
| MySQL Workbench | Database design and management |
| PowerShell | Application launcher |
| Visual Studio Code | Development environment |
| Git & GitHub | Version control |

---

## 🗄️ Database Architecture

CineManage uses a relational MySQL database named `cinemanage_db` consisting of five interconnected tables.

The database implements primary keys, foreign keys and one-to-many relationships to maintain referential integrity.

### Entity Relationship Diagram (EER)

![Database Architecture](images/database-architecture.png)

### Database Tables

| Table | Primary Key | Description |
|-------|-------------|-------------|
| clients | client_id | Client and business information |
| shoots | shoot_id | Shoot schedules and details |
| projects | project_id | Projects, deadlines and fees |
| payments | payment_id | Payment transactions |
| invoices | invoice_id | Generated invoice records |

### Database Relationships

- One client can have multiple shoots.
- One client can have multiple projects.
- One project can have multiple payments.
- One project can have multiple invoices.

```mermaid
erDiagram
    CLIENTS ||--o{ SHOOTS : schedules
    CLIENTS ||--o{ PROJECTS : commissions
    PROJECTS ||--o{ PAYMENTS : receives
    PROJECTS ||--o{ INVOICES : generates
```

---

## 🏗️ System Architecture

```mermaid
flowchart TD
    A[User] --> B[Java Swing Interface]
    B --> C[Application Logic]
    C --> D[JDBC]
    D --> E[MySQL Database]
```

The application uses JDBC and prepared SQL statements to communicate with the MySQL database.

User operations are processed through Java application logic and stored permanently in the relational database.

---

## 📂 Project Structure

```text
CineManage/
│
├── src/
│   ├── Main.java
│   ├── DB.java
│   ├── Dashboard.java
│   ├── CrudPanel.java
│   ├── RevenueChart.java
│   ├── InvoicePanel.java
│   └── SimplePdf.java
│
├── images/
│   ├── dashboard.png
│   ├── clients.png
│   ├── shoots.png
│   ├── projects.png
│   ├── payments.png
│   ├── invoices.png
│   └── database-architecture.png
│
├── lib/
│   └── README.txt
│
├── tests/
│   └── SmokeTest.java
│
├── .vscode/
│   └── settings.json
│
├── .gitignore
├── setup.sql
├── RunCineManage.ps1
├── TEST-RESULTS.txt
└── README.md
```

### Source Files

| File | Responsibility |
|------|----------------|
| Main.java | Application entry point and UI theme |
| DB.java | JDBC connection and database operations |
| Dashboard.java | Dashboard and navigation |
| CrudPanel.java | Reusable CRUD management interface |
| RevenueChart.java | Monthly revenue visualization |
| InvoicePanel.java | Invoice generation and management |
| SimplePdf.java | PDF invoice export |
| SmokeTest.java | Basic application testing |

---

## 🚀 Getting Started

### Prerequisites

Make sure the following tools are installed:

- Java JDK 21 or newer
- MySQL Server 8.0 or newer
- MySQL Workbench
- MySQL Connector/J
- Windows PowerShell
- Git
- Visual Studio Code (optional)

### Step 1: Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/CineManage.git
cd CineManage
```

Alternatively, download the repository as a ZIP file and extract it.

### Step 2: Configure JDBC

Download MySQL Connector/J from the official website:

https://dev.mysql.com/downloads/connector/j/

Extract the downloaded archive and place the Connector/J JAR file inside the `lib` folder.

```text
lib/
└── mysql-connector-j.jar
```

The exact JAR filename may vary depending on the downloaded version.

### Step 3: Configure MySQL

Open MySQL Workbench and connect to your local MySQL server as a database administrator.

Create the application database user if it does not already exist:

```sql
CREATE USER IF NOT EXISTS 'cinemanage_user'@'localhost'
IDENTIFIED BY 'YOUR_STRONG_PASSWORD';
```

Replace the placeholder password with your own strong password.

Open and execute the `setup.sql` file provided in the repository.

The script creates the required database, tables and permissions without deleting existing client records.

Back up existing data and verify schema compatibility before running the setup script.

### Step 4: Verify the Database

```sql
USE cinemanage_db;

SHOW TABLES;
```

The following tables should be available:

```text
clients
invoices
payments
projects
shoots
```

### Step 5: Run the Application

Open the CineManage project folder in Visual Studio Code.

Open a PowerShell terminal and execute:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\RunCineManage.ps1
```

Enter your CineManage database password when prompted.

The launcher automatically compiles the Java source files, loads the JDBC driver and starts the application.

No Maven installation is required.

---

## 🔐 Security

- Database passwords are not hardcoded.
- Credentials are configured through environment variables.
- Prepared statements are used for database operations.
- A dedicated MySQL user provides limited database permissions.
- Foreign key constraints protect related database records.
- Compiled files and external JAR files are excluded using `.gitignore`.
- Database passwords and private client information should never be committed to GitHub.

---

## 🧪 Testing

The Java source code has been compiled successfully.

### Automated Smoke Tests

- Module definition testing
- Currency formatting
- Revenue chart rendering
- PDF invoice generation

Run the following commands after compiling the application:

```powershell
javac -encoding UTF-8 -cp "build;lib/*" -d build tests/SmokeTest.java
```

```powershell
java -Djava.awt.headless=true -cp "build;lib/*" SmokeTest
```

Expected output:

```text
All smoke tests passed.
```

The application has also been launched on Windows with a connected MySQL database. Full integration and edge-case testing remain areas for further development.

---

## ⚠️ Troubleshooting

| Problem | Solution |
|---------|----------|
| Password not configured | Start the application using the PowerShell launcher |
| Access denied | Verify the application database username and password |
| No suitable driver | Check whether the JDBC JAR is inside the lib folder |
| Communications link failure | Start MySQL Server and verify port 3306 |
| Table does not exist | Execute setup.sql in MySQL Workbench |
| Launcher file not found | Open the correct CineManage project folder |
| Existing records missing | Verify the database connection and table contents |

---

## ⚠️ Current Limitations

- Designed for local desktop use.
- Requires a running MySQL server.
- The built-in PDF exporter supports ASCII text.
- Generated invoices are basic service invoices, not GST-compliance templates.
- Multi-user authentication is not currently implemented.

---

## 🔮 Future Enhancements

- [ ] Modern UI improvements
- [ ] User login and authentication
- [ ] Automated shoot reminders
- [ ] Advanced revenue analytics
- [ ] CSV and Excel export
- [ ] Custom invoice templates
- [ ] Automated database backup
- [ ] Cloud database integration
- [ ] Spring Boot web application
- [ ] Mobile-friendly interface

---

## 📚 Learning Outcomes

Working on this project helped me explore:

- Object-oriented programming (OOP)
- Java Swing and AWT
- Event-driven programming
- CRUD operations
- JDBC database connectivity
- SQL queries and joins
- Relational database design
- Primary and foreign keys
- Exception handling
- PDF document generation
- Git and GitHub
- Application development and testing

This project was developed as a learning project with AI-assisted development, bringing together programming, database management and real-world content creation workflows.

---

## 👨‍💻 Developer

### Aman Kumar Jha

**B.Tech Student | Java & DSA Learner | Cinematographer & Content Creator**

- 🎓 University: Parul University
- 🎬 Brand: Aman.X.Cinematic
- 📷 Instagram: [@aman.x.cinematic](https://www.instagram.com/aman.x.cinematic/)
- 🌐 Portfolio: [View My Portfolio](https://amanjha-portfolio.ai.studio/)

---

## ⭐ Support

If you find this project interesting, consider giving this repository a star.

Feedback and suggestions are always welcome.

---

<p align="center">
  <b>CineManage – Where Technology Meets Creativity</b>
</p>

<p align="center">
  Developed by Aman Kumar Jha | Aman.X.Cinematic
</p>