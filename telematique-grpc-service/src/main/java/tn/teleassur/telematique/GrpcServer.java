package tn.teleassur.telematique;

import io.grpc.Server;
import io.grpc.ServerBuilder;

import java.io.IOException;

public class GrpcServer {

    public static void main(String[] args) throws IOException, InterruptedException {
        // Serveur gRPC du service telematique (port 9090)
        Server server = ServerBuilder.forPort(9090)
                .addService(new TelematiqueServiceImpl())
                .build();
        server.start();
        System.out.println("Serveur gRPC Telematique demarre sur le port 9090");
        server.awaitTermination();
    }
}
