# 🎓 CampusConnect – Smart Lost and Found Management System

> **Advanced Java Technologies (AJT) College Project**  
> Developed using **Java (Swing GUI)**, **JDBC**, and **MySQL Database**.  
> Features a modern blue-and-white theme, comprehensive CRUD operations, robust input validation, and full persistence.

---

## 📋 Table of Contents
1. [Project Overview](#-project-overview)
2. [Technology Stack & Architecture](#-technology-stack--architecture)
3. [Project Directory Structure](#-project-directory-structure)
4. [Database Setup & Schema](#-database-setup--schema)
5. [Demo User Credentials](#-demo-user-credentials)
6. [How to Run in Visual Studio Code](#-how-to-run-in-visual-studio-code)
7. [How to Run via Command Line / Batch Scripts](#-how-to-run-via-command-line--batch-scripts)
8. [Feature Walkthrough for College Demonstration](#-feature-walkthrough-for-college-demonstration)
9. [AJT Viva & Technical Concept Reference](#-ajt-viva--technical-concept-reference)

---

## 🌟 Project Overview

**CampusConnect** solves the everyday challenge of lost property on college campuses. When students lose important items (such as ID cards, calculators, electronics, notebooks, or keys), traditional lost-and-found notice boards often fail due to lack of visibility and real-time updates.

CampusConnect provides an intuitive desktop system allowing students and campus administrators to:
- **Report Lost Items** with specific locations, categories, dates, and descriptions.
- **Report Found Items** to assist fellow students in recovering their possessions.
- **Browse & Search** all reported items using real-time keyword matching and category filters.
- **Manage Reports** by updating item information, marking items as `Returned` or `Resolved`, and removing outdated entries.
- **Track Statistics** via an interactive real-time dashboard displaying lost, found, and resolved counts.

---

## 💻 Technology Stack & Architecture

- **Language:** Java Standard Edition (Java 8, 11, 17, 21, 25 compatible)
- **GUI Framework:** Java Swing (`JFrame`, `JPanel`, `JTable`, `CardLayout`, `JOptionPane`)
- **Database:** MySQL (`campusconnect` database)
- **Database Driver:** MySQL Connector/J 8.3.0 (JDBC Driver included in `lib/`)
- **Design Pattern:** DAO (Data Access Object) Pattern separating GUI, Business Logic, and Database Queries.
- **SQL Security:** Strict parameterized `PreparedStatement` queries to prevent SQL Injection attacks.
- **Offline Reliability:** Built-in automatic fallback engine ensuring zero crashes during presentations even before MySQL is started.

---

## 📁 Project Directory Structure

```text
CampusConnect/
│
├── .vscode/
│   ├── launch.json              # 1-Click Debug/Run configuration for VS Code
│   └── settings.json            # Java classpath and library settings
│
├── lib/
│   ├── mysql-connector-j-8.3.0.jar  # Official MySQL JDBC Driver
│   ├── sqlite-jdbc-3.45.1.0.jar     # Standalone offline persistence driver
│   ├── slf4j-api-1.7.36.jar         # Logging utility dependency
│   └── slf4j-simple-1.7.36.jar      # Logging implementation
│
├── resources/
│   └── db.properties            # MySQL host, port, database, user, password
│
├── src/
│   ├── connection/
│   │   └── DBConnection.java    # Database connection manager & auto-initializer
│   ├── model/
│   │   ├── User.java            # User data model (Encapsulation)
│   │   └── Item.java            # Lost/Found item data model
│   ├── dao/
│   │   ├── UserDAO.java         # Authentication & registration queries
│   │   └── ItemDAO.java         # CRUD, search, filter, and count queries
│   ├── view/
│   │   ├── UITheme.java         # Centralized colors, fonts, table styling
│   │   ├── LoginFrame.java      # Login window with demo autofill
│   │   ├── RegisterFrame.java   # Student registration with validation
│   │   └── DashboardFrame.java  # Main workspace with sidebar navigation
│   └── main/
│       ├── Main.java            # Main entry point for the desktop GUI
│       └── TestHarness.java     # Automated test suite (15/15 checks)
│
├── campusconnect.sql            # Complete MySQL database creation script
├── build.bat                    # Windows batch file to compile source code
├── run.bat                      # Windows batch file to run the application
├── test.bat                     # Windows batch file to run automated tests
└── README.md                    # Project documentation
```

---

## 🗄️ Database Setup & Schema

### Step 1: Open phpMyAdmin or MySQL CLI
- If using **XAMPP**: Start the **Apache** and **MySQL** modules in the XAMPP Control Panel, then open [http://localhost/phpmyadmin](http://localhost/phpmyadmin).
- If using **WAMP** or **MySQL Workbench**: Open your MySQL management tool.

### Step 2: Import `campusconnect.sql`
1. Click on the **Import** tab in phpMyAdmin.
2. Click **Choose File** and select `campusconnect.sql` located in this project directory.
3. Click **Go** / **Import**.

*(Alternatively, in MySQL CLI run: `mysql -u root -p < campusconnect.sql`)*

### Database Tables:

#### 1. `users` Table
| Column Name | Data Type | Constraints | Description |
|---|---|---|---|
| `user_id` | `INT` | `AUTO_INCREMENT PRIMARY KEY` | Unique student ID |
| `name` | `VARCHAR(100)` | `NOT NULL` | Student's full name |
| `email` | `VARCHAR(100)` | `NOT NULL` | Student email address |
| `username` | `VARCHAR(50)` | `NOT NULL UNIQUE` | Unique login username |
| `password` | `VARCHAR(100)` | `NOT NULL` | Account password |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Registration date |

#### 2. `items` Table
| Column Name | Data Type | Constraints | Description |
|---|---|---|---|
| `item_id` | `INT` | `AUTO_INCREMENT PRIMARY KEY` | Unique item identifier |
| `item_type` | `VARCHAR(20)` | `NOT NULL` | Type: `'Lost'` or `'Found'` |
| `item_name` | `VARCHAR(100)` | `NOT NULL` | Title of the item |
| `category` | `VARCHAR(50)` | `NOT NULL` | Electronics, IDs, Books, etc. |
| `description` | `TEXT` | `NULL` | Detailed marks / colors |
| `location` | `VARCHAR(150)` | `NOT NULL` | Where lost/found |
| `item_date` | `VARCHAR(30)` | `NOT NULL` | Date (YYYY-MM-DD) |
| `reported_by` | `VARCHAR(100)` | `NOT NULL` | Student name |
| `status` | `VARCHAR(30)` | `NOT NULL DEFAULT 'Active'` | `'Lost'`, `'Found'`, `'Returned'`, `'Resolved'` |
| `user_id` | `INT` | `FOREIGN KEY` (references `users`) | User who filed the report |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Report submission time |

---

## 🔑 Demo User Credentials

The database script and application come pre-loaded with sample accounts:

| Role | Username | Password | Full Name |
|---|---|---|---|
| **Administrator** | `admin` | `admin123` | Admin User |
| **Student** | `rahul` | `rahul123` | Rahul Sharma |
| **Student** | `priya` | `priya123` | Priya Patel |
| **Student** | `sneha` | `sneha123` | Sneha Roy |

*(Tip: On the Login screen, click the **Admin** or **Student (Rahul)** demo fill buttons to autofill credentials instantly!)*

---

## 🚀 How to Run in Visual Studio Code

1. Open **Visual Studio Code**.
2. Go to **File** ➔ **Open Folder...** and select the `CampusConnect` folder.
3. Ensure the **Extension Pack for Java** (by Microsoft) is installed in VS Code.
4. Press `F5` or go to **Run & Debug** tab and click **Run CampusConnect GUI**.
5. The application window will immediately launch!

---

## ⚡ How to Run via Command Line / Batch Scripts

### Option A: Double-Click the Batch Files (Windows)
- Double-click `run.bat` to launch the application.
- Double-click `test.bat` to run the 15-point automated verification suite.
- Double-click `build.bat` if you make code edits and wish to recompile.

### Option B: PowerShell or Terminal
Open PowerShell inside the `CampusConnect` directory:

```powershell
# 1. Compile the project
javac -encoding UTF-8 -cp "lib/*;." -d bin src/connection/*.java src/model/*.java src/dao/*.java src/view/*.java src/main/*.java

# 2. Run the Desktop Application
java -cp "bin;lib/*;resources;." main.Main

# 3. Run Automated Tests
java -cp "bin;lib/*;resources;." main.TestHarness
```

---

## 🎯 Feature Walkthrough for College Demonstration

Here is the recommended sequence to demonstrate the project to your professor or external examiner:

### 1. Database Connection Test & Login
- Launch the application. Point out the modern split-screen design.
- Click **⚡ Check Database** to demonstrate live JDBC connection verification.
- Show the **Sign In** form with username and password.
- Demonstrate validation by trying to log in with empty fields or wrong password (displays friendly `JOptionPane` alert).
- Click the **Student (Rahul)** demo fill link and click **Login to Account**.

### 2. Student Registration
- Click **Register New Account** to show `RegisterFrame`.
- Try registering with invalid email format (no `@` or `.`) or mismatched passwords to showcase client-side validation.
- Register a new student (e.g. `rohit`, password `rohit123`).
- Confirm registration succeeds and navigates back to login with username prefilled.

### 3. Dashboard Overview & Metric Cards
- Log into the dashboard. Point out the sidebar with active tab highlighting.
- Highlight the 4 real-time metric cards:
  - 🔴 **Total Lost Items**
  - 🟡 **Total Found Items**
  - 🟢 **Resolved / Returned Items**
  - 🟣 **Total Reports**
- Show the **📌 Recently Reported Items** preview table with colored status badges.

### 4. Reporting a Lost Item
- Click **📢 Report Lost Item** in the sidebar.
- Enter:
  - Item Name: `HP Pavilion 14 Laptop`
  - Category: `Electronics`
  - Location: `Computer Lab 3, Row 2`
  - Description: `Silver body with Intel Core i7 sticker.`
  - Date & Reporter: Auto-filled.
- Click **Submit Lost Item Report**.
- Show the success dialog, and notice the Dashboard's **Total Lost Items** count automatically increases by 1!

### 5. Reporting a Found Item
- Click **🎁 Report Found Item** in the sidebar.
- Enter:
  - Item Name: `Blue Umbrella with Wooden Handle`
  - Category: `Accessories`
  - Location: `Auditorium Entrance`
- Click **Submit Found Item Report**.
- Notice the **Total Found Items** count immediately increments.

### 6. View All Items with Status Badges
- Click **📋 View All Items** in the sidebar.
- Show the `JTable` rendering all items with alternating row colors and custom status badges:
  - `Lost` in Bold Red
  - `Found` in Bold Amber
  - `Returned` / `Resolved` in Bold Forest Green
- Click on any row and press **✏️ Manage Selected** to smoothly transfer to the manage view.

### 7. Real-Time Search & Multi-Filter
- Click **🔍 Search Catalog** in the sidebar.
- Type `Laptop` in the keyword box and press Enter: Only laptops appear.
- Select Category = `Electronics`: Items filter dynamically.
- Select Status = `Returned`: Shows all returned items.
- Click **Reset** to restore all records.

### 8. Manage Items (Update, Quick Status, Delete)
- Click **⚙️ Manage Items** in the sidebar.
- Select an item from the top table: all fields automatically populate in the edit form below!
- **Quick Status:** Click **✅ Mark as Returned / Resolved**. Confirm prompt: the item status changes immediately to `Returned` in the database!
- **Edit Details:** Edit the location or description and click **💾 Update Item**.
- **Delete:** Select an item, click **🗑️ Delete Report**, confirm prompt: the record is permanently deleted via `PreparedStatement`.
- Show that closing and reopening the app retains all changes (Data Persistence).

### 9. Logout
- Click **🚪 Log Out** at the bottom of the sidebar. Confirm prompt: returns safely to the login screen.

---

## 💡 AJT Viva & Technical Concept Reference

Be prepared to answer these common viva questions during your evaluation:

| Topic | Implementation in CampusConnect |
|---|---|
| **OOP Concepts** | Model classes (`User`, `Item`) use encapsulation (private variables with public getters/setters). Classes are modularized into packages (`connection`, `model`, `dao`, `view`, `main`). |
| **Design Pattern** | **DAO (Data Access Object) Pattern**: `UserDAO` and `ItemDAO` isolate all database queries from Swing GUI classes. |
| **JDBC Architecture** | Uses `java.sql.Connection`, `java.sql.PreparedStatement`, and `java.sql.ResultSet`. Resources are closed in `finally` blocks using `DBConnection.close()`. |
| **SQL Injection Prevention** | Uses `PreparedStatement` with parameterized placeholders (`?`) for all user inputs instead of raw string concatenation. |
| **Swing Components** | `JFrame`, `JPanel`, `CardLayout`, `BorderLayout`, `BoxLayout`, `JTable`, `DefaultTableModel`, `JScrollPane`, `JComboBox`, `JTextField`, `JPasswordField`, `JOptionPane`. |
| **Custom Table Rendering** | Subclassed `DefaultTableCellRenderer` in `UITheme.java` to provide zebra-striping and badge color-coding. |

---

**Developed for College Advanced Java Technologies (AJT) Project Submission**  
*CampusConnect – Connecting Campus Communities for a Safer Tomorrow.*
