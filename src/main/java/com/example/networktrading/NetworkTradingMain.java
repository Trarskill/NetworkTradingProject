package com.example.networktrading;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;



// # !!! BEFORE STARTING, you MUST change serverTimezone in your OS to UTC or get FATAL:
// # --- run
// # 1. docker-compose up -d
// # 2.1 mvn spring-boot:run
// # 2.2 mvn clean package
// # 2.2 java -jar target/NetworkTradingProject-0.0.2-SNAPSHOT.jar
// # --- exit
// # docker-compose down
// # !!! FATAL: invalid value for parameter "TimeZone": "Europe/Kiev"
// # docker exec -it postgresSQL psql -U user -d mydb
// # SHOW TIMEZONE;
@SpringBootApplication
@Controller
public class NetworkTradingMain {
    public static void main(String[] args) {
        SpringApplication.run(NetworkTradingMain.class, args);
    }

    // --- ГОЛОВНА СТОРІНКА ---
    @GetMapping("/")
    public String showHomePage() {
        return "index";
    }

}
