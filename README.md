# Personal Finance Manager

A Java Swing desktop application integrated with MySQL for user authentication and personal finance tracking.

---

## 🚀 Features
- **User Authentication:** Login and Sign Up / Registration functionality.
- **Database Integration:** Connects to MySQL using JDBC (`PreparedStatement`).
- **Interactive UI:** Clean desktop GUI built with Java Swing and custom layouts.
- **Dashboard:** Interactive personal finance overview.

---

## 🛠️ Tech Stack
- **Language:** Java (JDK 8+)
- **GUI Framework:** Java Swing (`JFrame`, `JPanel`, `JOptionPane`)
- **Database:** MySQL
- **Database Driver:** MySQL Connector/J

---

## 🔧 Setup & Installation

### Step 1: Database Setup
Execute the following SQL queries in MySQL Workbench or Command Line to set up your database:

```sql
CREATE DATABASE IF NOT EXISTS userinfo;
USE userinfo;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL
);

### Step 2: Configuration
Create a config.properties file in your root project directory (same level as src):

Properties

db.url=jdbc:mysql://localhost:3306/userinfo
db.username=root
db.password=YOUR_MYSQL_PASSWORD

### Step 3: Run the Application
Add mysql-connector-j.jar to your project libraries in NetBeans.

Compile and run Login.java.