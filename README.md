# Banking Management System

## Introduction

This is a web-based application for performing core banking operations. Java Servlets, JSP, JDBC, MySQL and Apache Maven are used for building this application and it is designed to run on Apache Tomcat 10 (Jakarta EE). This application provides secure user authentication, session management and core banking operations through a clean web interface.

## Features
- User Authentication: Secure user registration and login handled via AuthServlet.
- Session Management & Access Control:
   * Protected dashboard access using AuthFilter to prevent unauthorized access and browser back-button caching.
   * Safe session invalidation via LogoutServlet and a 15-minute session timeout configured in web.xml.
- Banking Operations: Deposit, withdraw, money transfer, and balance inquiry handled through TransactionServlet and BankingDAO.
- Database Integration: MySQL database connectivity managed via DBConnection using JDBC and PreparedStatement.
- Servlet Lifecycle: Explicit lifecycle handling (init(), doGet()/doPost(), destroy()) implemented across servlets.

## Tech Stack

- Backend: Java (JDK), Jakarta Servlets, JSP, JDBC
- Frontend: HTML, CSS, JSP (index.jsp, dashboard.jsp)
- Database: MySQL
- Build Tool: Apache Maven
- Web Server: Apache Tomcat 10.x

## Structure
```text
 Online-Banking-System-Project-main/
 ├── pom.xml
 ├── README.md
 └── src/
    └── main/
        ├── schema.sql
        ├── java/
        │   └── BankingManagementSystem/
        │       ├── dao/
        │       │   └── BankingDAO.java
        │       ├── servlet/
        │       │   ├── AuthFilter.java
        │       │   ├── AuthServlet.java
        │       │   ├── LogoutServlet.java
        │       │   └── TransactionServlet.java
        │       └── util/
        │           └── DBConnection.java
        └── webapp/
            ├── WEB-INF/
            │   └── web.xml
            ├── index.jsp
            └── dashboard.jsp
```
            
## Setup & Installation
**1. Database setup :**
  - Open MySQL Workbench or MySQL Command Line Client.
  - Run src/main/schema.sql to create the banking_system database and its tables.

**2. Configure Database Credentials :**
  - Open src/main/java/BankingManagementSystem/util/DBConnection.java.
  - Update the MySQL URL, username, and password to match your local MySQL installation.

**3. Build the Project :**
  - Open a terminal in the project root directory and run:
    mvn clean package
  - This generates the .war file inside the target/ folder.

**4. Deploy & Run on Apache Tomcat 10 :**
  - Copy `target/OnlineBankingSystem.war` into your Tomcat 10 `webapps/` folder (or run it directly via VS Code's Community
    Server Connectors).
  - Start Tomcat (`bin/startup.bat` on Windows) and open `http://localhost:8080/OnlineBankingSystem/` in your browser.
    




