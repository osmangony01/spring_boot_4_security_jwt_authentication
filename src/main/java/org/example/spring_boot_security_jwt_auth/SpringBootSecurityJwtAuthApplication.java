package org.example.spring_boot_security_jwt_auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.github.cdimascio.dotenv.Dotenv;
@SpringBootApplication
public class SpringBootSecurityJwtAuthApplication {

    public static void main(String[] args) {

        // Load .env BEFORE Spring starts
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();

        dotenv.entries().forEach(entry ->
                System.setProperty(entry.getKey(), entry.getValue())
        );

        SpringApplication.run(SpringBootSecurityJwtAuthApplication.class, args);
    }

}
