package tn.teleassur.dashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Service GraphQL : stocke et expose les fiches d'accident du tableau de bord
@SpringBootApplication
public class DashboardGraphqlApplication {

    public static void main(String[] args) {
        SpringApplication.run(DashboardGraphqlApplication.class, args);
    }
}
