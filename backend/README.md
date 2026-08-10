# SmartSpend – Expense Tracker

SmartSpend is a simple Expense Tracker application developed using **Java**, **Spring Boot**, **Spring MVC**, **Spring Data JPA**, **Hibernate**, **MySQL**, and **Maven**.

---

## Features

- User Registration
- Login with BCrypt Password Encryption
- Expense Management (CRUD)
- Category Management
- Budget Management
- Dashboard Statistics
- Search Expenses
- Filter Expenses
- Sort Expenses
- Monthly Expense Summary
- Budget Alert
- PDF Report Generation
- Excel Report Generation
- otp verification and reset password via email
- send monthly email

---

## Technology Stack

- Java 21
- Spring Boot 3
- Spring MVC
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- Lombok
- Bean Validation
- BCrypt
- Apache POI
- iText PDF

---

## Project Structure

```
SmartSpend
│
├── src
│   ├── main
│   │   ├── java
│   │   └── resources
│
├── pom.xml
├── database.sql
└── README.md
```

---

## Database

Create a MySQL database.

```sql
CREATE DATABASE smartspend;
```

Update the username and password inside

```
src/main/resources/application.properties
```

---

## Run the Project

Clone the repository

```bash
git clone https://github.com/your-username/SmartSpend.git
```

Open the project in IntelliJ IDEA.

Run

```
SmartSpendApplication.java
```

The application will start on

```
http://localhost:8080
```

---

## Maven Build

```bash
mvn clean install
```

Run

```bash
mvn spring-boot:run
```

---

## Author

SmartSpend

Java Spring Boot Expense Tracker
