package tn.teleassur.orchestrateur;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

// Orchestrateur : enchaine SOAP, REST et GraphQL a chaque alerte gRPC
@SpringBootApplication
@EnableFeignClients
public class OrchestrateurApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrchestrateurApplication.class, args);
    }
}
