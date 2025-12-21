# # NetworkTradingProject (Spring Boot + Spring Data JDBC)

---

## 🇬🇧 English

### 📘 Description

This is a web application developed for educational purposes on Spring Boot, 
which implements full CRUD operations for Users, Products, and Orders.
The PostgreSQL database is completely isolated and runs in a Docker container. 
Spring Security (Role-based access), BCrypt password hashing.
The entire stack (App + Database) runs in Docker containers via Docker Compose.
Spring Data JDBC data access technology.

### 🛠 Tech Stack
* Java 21
* Spring Boot 3.x (Web, Data JDBC, Security)
* PostgreSQL 15
* Thymeleaf
* Docker & Docker Compose
* Maven
---

## 🇺🇦 Українська

### 📘 Опис

Це веб-додаток, розроблений для навчальних цілей на Spring Boot,
який реалізує повні операції CRUD для користувачів, продуктів і замовлень.
База даних PostgreSQL повністю ізольована і працює в контейнері Docker.
Spring Security (доступ на основі ролей), хешування паролів BCrypt.
Весь стек (додаток + база даних) працює в контейнерах Docker через Docker Compose.
Технологія доступу до даних Spring Data JDBC.

### 🛠 Технології
* Java 21
* Spring Boot 3.x
* PostgreSQL 15
* Thymeleaf
* Docker & Docker Compose
* Maven
* 
---

## 🚀 How to Run / Як запустити

### 1️⃣ Prerequisites:
* **Docker** (Required / Обов'язково)
* **JDK 21** & **Maven** (Only for local development / Тільки для локальної розробки)

### 2️⃣ Configuration (.env):
Create a `.env` file in the root directory to store database credentials securely.

**Example for `.env`:**
```properties
DB_USERNAME=username
DB_PASSWORD=password
DB_NAME=networktrading
```

### 3️⃣ Run with Docker (Recommended)
Build and start the application and database containers with a single command.

```
docker compose up --build
```
The app will be available at: http://localhost:8080

Admin credentials: admin@example.com / admin123 (created automatically).

## 🛑 How to Stop
To stop containers and remove networks: `Ctrl + C` or 
```
docker-compose down
```