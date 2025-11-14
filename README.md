# NetworkTradingProject (Spring Boot + Spring Data JDBC)

---

## 🇬🇧 English

### 📘 Description

This is a web application developed for educational purposes on Spring Boot, which implements full CRUD.
The PostgreSQL database is completely isolated and runs in a Docker container. 
Spring Data JDBC data access technology. Maven build system.

---

## 🇺🇦 Українська

### 📘 Опис

Це веб-застосунок, розроблений в навчальних цілях на Spring Boot, який реалізує повний CRUD.
База даних PostgreSQL повністю ізольована і запускається в Docker-контейнері.
Технологія доступу до даних Spring Data JDBC. Система збірки Maven.

---

## 🚀 How to Run

### You will need:
```
JDK 21 (or newer)
Docker (required)
Maven (or you can use the built-in Maven Wrapper mvnw)
```
### Next steps:
1. Run Docker compose
```bash
docker-compose up -d
```
2.  Run Spring Boot application
```bash
mvn clean package
```
```bash
java -jar target/NetworkTradingProject-0.0.2-SNAPSHOT.jar
```
or 
```bash
.\mvnw.cmd spring-boot:run
```
If it does not start, read the comments in java class - NetworkTradingMain.java.

## 🛑 How to Stop
```
Ctrl + C
docker-compose down
```