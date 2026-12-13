package tn.teleassur.orchestrateur.workflow;

import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tn.teleassur.telematique.stub.TelematiqueServiceGrpc;
import tn.teleassur.telematique.stub.Telematique.Abonnement;
import tn.teleassur.telematique.stub.Telematique.AlerteAccident;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

// S'abonne au flux d'alertes gRPC et declenche le workflow pour chaque accident
@Component
public class AbonnementAlertes {

    private static final Logger log = LoggerFactory.getLogger(AbonnementAlertes.class);

    private final WorkflowPriseEnCharge workflow;
    private final TelematiqueServiceGrpc.TelematiqueServiceStub stub;
    private final ScheduledExecutorService planificateur = Executors.newSingleThreadScheduledExecutor();

    public AbonnementAlertes(WorkflowPriseEnCharge workflow,
                             @Value("${services.grpc.host}") String hote,
                             @Value("${services.grpc.port}") int port) {
        this.workflow = workflow;
        this.stub = TelematiqueServiceGrpc.newStub(ManagedChannelBuilder.forAddress(hote, port).usePlaintext().build());
    }

    // Abonnement lance une fois l'application demarree
    @EventListener(ApplicationReadyEvent.class)
    public void abonner() {
        log.info("Abonnement aux alertes du service gRPC...");
        stub.suivreAlertes(Abonnement.newBuilder().setAbonne("orchestrateur-service").build(),
                new StreamObserver<>() {
                    @Override
                    public void onNext(AlerteAccident alerte) {
                        workflow.traiter(alerte);
                    }

                    @Override
                    public void onError(Throwable t) {
                        log.warn("Flux gRPC indisponible ({}) : nouvel essai dans 5 s", t.getMessage());
                        reessayer();
                    }

                    @Override
                    public void onCompleted() {
                        log.warn("Flux gRPC ferme par le serveur : nouvel essai dans 5 s");
                        reessayer();
                    }
                });
    }

    // Reconnexion automatique si le service gRPC est indisponible ou redemarre
    private void reessayer() {
        planificateur.schedule(this::abonner, 5, TimeUnit.SECONDS);
    }
}
