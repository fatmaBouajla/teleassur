package tn.teleassur.telematique;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import io.grpc.stub.StreamObserver;
import tn.teleassur.telematique.stub.Telematique.Abonnement;
import tn.teleassur.telematique.stub.Telematique.Accuse;
import tn.teleassur.telematique.stub.Telematique.AlerteAccident;
import tn.teleassur.telematique.stub.Telematique.MesureVehicule;
import tn.teleassur.telematique.stub.TelematiqueServiceGrpc;

public class TelematiqueServiceImpl extends TelematiqueServiceGrpc.TelematiqueServiceImplBase {

    // Seuils de deceleration (en g) : alerte a partir de 4 g, GRAVE a partir de 8 g
    private static final double SEUIL_CHOC = 4.0;
    private static final double SEUIL_GRAVE = 8.0;

    // Flux ouverts des abonnes aux alertes (ex. orchestrateur)
    private final List<StreamObserver<AlerteAccident>> abonnes = new CopyOnWriteArrayList<>();
    // Derniere vitesse connue par vehicule, pour estimer la vitesse avant le choc
    private final Map<String, Double> derniereVitesse = new ConcurrentHashMap<>();

    @Override
    // Streaming client : recoit les mesures d'un boitier, renvoie un accuse a la fin
    public StreamObserver<MesureVehicule> envoyerMesures(StreamObserver<Accuse> responseObserver) {
        return new StreamObserver<>() {
            private int nombreMesures = 0;
            private int nombreAlertes = 0;

            @Override
            public void onNext(MesureVehicule mesure) {
                nombreMesures++;
                Double vitessePrecedente = derniereVitesse.put(mesure.getImmatriculation(), mesure.getVitesse());
                System.out.printf("Mesure %s : %.1f km/h, %.2f g%n",
                        mesure.getImmatriculation(), mesure.getVitesse(), mesure.getDeceleration());

                // Choc detecte : construction et diffusion d'une alerte
                if (mesure.getDeceleration() >= SEUIL_CHOC) {
                    nombreAlertes++;
                    AlerteAccident alerte = AlerteAccident.newBuilder()
                            .setImmatriculation(mesure.getImmatriculation())
                            .setGravite(mesure.getDeceleration() >= SEUIL_GRAVE ? "GRAVE" : "MOYENNE")
                            .setVitesseAvantChoc(vitessePrecedente != null ? vitessePrecedente : mesure.getVitesse())
                            .setDeceleration(mesure.getDeceleration())
                            .setLatitude(mesure.getLatitude())
                            .setLongitude(mesure.getLongitude())
                            .setTimestamp(mesure.getTimestamp())
                            .build();
                    diffuser(alerte);
                }
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Flux de mesures interrompu : " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                responseObserver.onNext(Accuse.newBuilder()
                        .setNombreMesuresRecues(nombreMesures)
                        .setNombreAlertes(nombreAlertes)
                        .build());
                responseObserver.onCompleted();
            }
        };
    }

    @Override
    // Streaming serveur : le flux reste ouvert pour pousser les alertes futures
    public void suivreAlertes(Abonnement abonnement, StreamObserver<AlerteAccident> responseObserver) {
        abonnes.add(responseObserver);
        System.out.println("Nouvel abonne aux alertes : " + abonnement.getAbonne() + " (total : " + abonnes.size() + ")");
    }

    // Envoie l'alerte a tous les abonnes ; un abonne deconnecte est retire
    private void diffuser(AlerteAccident alerte) {
        System.out.println("ALERTE " + alerte.getGravite() + " pour " + alerte.getImmatriculation()
                + " -> diffusion a " + abonnes.size() + " abonne(s)");
        for (StreamObserver<AlerteAccident> abonne : abonnes) {
            try {
                // onNext n'est pas thread-safe : un seul envoi a la fois par flux
                synchronized (abonne) {
                    abonne.onNext(alerte);
                }
            } catch (RuntimeException e) {
                abonnes.remove(abonne);
                System.out.println("Abonne deconnecte retire (" + e.getMessage() + ")");
            }
        }
    }
}
