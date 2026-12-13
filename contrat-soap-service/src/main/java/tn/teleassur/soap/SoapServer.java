package tn.teleassur.soap;

import jakarta.xml.ws.Endpoint;
import jakarta.xml.ws.handler.Handler;

import java.util.List;

public class SoapServer {

    public static void main(String[] args) {
        // Jeton partage attendu dans l'en-tete SOAP de chaque requete
        String jeton = System.getenv().getOrDefault("SOAP_TOKEN", "TeleAssur-Jeton-SOAP-Demo-2026");

        String url = "http://0.0.0.0:8081/ws/contrats";
        Endpoint endpoint = Endpoint.create(new ContratAssuranceService());
        // Le handler controle le jeton avant l'appel des operations
        List<Handler> chaine = List.of(new JetonSoapHandler(jeton));
        endpoint.getBinding().setHandlerChain(chaine);
        endpoint.publish(url);
        System.out.println("Service SOAP demarre. WSDL : http://localhost:8081/ws/contrats?wsdl");
    }
}
