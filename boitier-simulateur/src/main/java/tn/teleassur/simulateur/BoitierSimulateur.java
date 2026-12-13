package tn.teleassur.simulateur;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import tn.teleassur.telematique.stub.TelematiqueServiceGrpc;
import tn.teleassur.telematique.stub.Telematique.Accuse;
import tn.teleassur.telematique.stub.Telematique.MesureVehicule;

import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

// Simule le boitier telematique d'un vehicule qui envoie ses mesures en streaming gRPC
public class BoitierSimulateur {

    public static void main(String[] args) throws InterruptedException {
        // Arguments : immatriculation, hote et port gRPC (valeurs par defaut sinon)
        String immatriculation = args.length > 0 ? args[0] : "123 TU 4567";
        String hote = args.length > 1 ? args[1] : System.getenv().getOrDefault("GRPC_HOST", "localhost");
        int port = Integer.parseInt(args.length > 2 ? args[2] : System.getenv().getOrDefault("GRPC_PORT", "9090"));

        ManagedChannel canal = ManagedChannelBuilder.forAddress(hote, port).usePlaintext().build();
        TelematiqueServiceGrpc.TelematiqueServiceStub stub = TelematiqueServiceGrpc.newStub(canal);

        // Permet d'attendre l'accuse final du serveur avant de fermer le canal
        CountDownLatch fin = new CountDownLatch(1);

        StreamObserver<Accuse> reponse = new StreamObserver<>() {
            @Override
            public void onNext(Accuse accuse) {
                System.out.println("Accuse du serveur : " + accuse.getNombreMesuresRecues()
                        + " mesures recues, " + accuse.getNombreAlertes() + " alerte(s) declenchee(s)");
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Erreur gRPC : " + t.getMessage());
                fin.countDown();
            }

            @Override
            public void onCompleted() {
                fin.countDown();
            }
        };

        // Streaming client : plusieurs mesures envoyees, un seul accuse en retour
        StreamObserver<MesureVehicule> flux = stub.envoyerMesures(reponse);
        Random random = new Random();
        double latitude = 36.8065;
        double longitude = 10.1815;
        double vitesse = 0;

        System.out.println("Boitier " + immatriculation + " connecte a " + hote + ":" + port);
        // 10 mesures de conduite normale (~80-90 km/h, faible deceleration)
        for (int i = 1; i <= 10; i++) {
            vitesse = 80 + random.nextDouble() * 10;
            latitude += 0.0005;
            longitude += 0.0004;
            envoyer(flux, immatriculation, vitesse, random.nextDouble() * 0.8, latitude, longitude);
            Thread.sleep(1000);
        }
        // Choc violent (9 g) : declenche une alerte GRAVE cote serveur
        envoyer(flux, immatriculation, 0, 9.0, latitude, longitude);

        flux.onCompleted();
        fin.await(10, TimeUnit.SECONDS);
        canal.shutdown();
    }

    private static void envoyer(StreamObserver<MesureVehicule> flux, String immatriculation, double vitesse,
                                double deceleration, double latitude, double longitude) {
        MesureVehicule mesure = MesureVehicule.newBuilder()
                .setImmatriculation(immatriculation)
                .setVitesse(vitesse)
                .setDeceleration(deceleration)
                .setLatitude(latitude)
                .setLongitude(longitude)
                .setTimestamp(System.currentTimeMillis())
                .build();
        flux.onNext(mesure);
        System.out.printf("Mesure envoyee : %.1f km/h, %.2f g (%.4f, %.4f)%n", vitesse, deceleration, latitude, longitude);
    }
}
