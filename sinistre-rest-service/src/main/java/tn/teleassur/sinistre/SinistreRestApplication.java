package tn.teleassur.sinistre;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Service REST de gestion des sinistres et des depannages (PostgreSQL)
@SpringBootApplication
public class SinistreRestApplication {

    public static void main(String[] args) {
        SpringApplication.run(SinistreRestApplication.class, args);
    }
}
