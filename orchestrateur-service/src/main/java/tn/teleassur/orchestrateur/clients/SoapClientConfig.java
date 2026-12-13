package tn.teleassur.orchestrateur.clients;

import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.handler.Handler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tn.teleassur.orchestrateur.soap.ContratAssuranceService;
import tn.teleassur.orchestrateur.soap.ContratAssuranceWS;

import java.util.List;

@Configuration
public class SoapClientConfig {

    // Proxy SOAP genere depuis le WSDL, redirige vers l'adresse configuree et muni du jeton
    @Bean
    public ContratAssuranceService contratAssuranceService(@Value("${services.soap.url}") String adresseSoap,
                                                           @Value("${services.soap.token}") String jetonSoap) {
        ContratAssuranceService proxy = new ContratAssuranceWS().getContratAssuranceServicePort();
        BindingProvider binding = (BindingProvider) proxy;
        binding.getRequestContext().put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, adresseSoap);
        List<Handler> chaine = List.of(new JetonSoapClientHandler(jetonSoap));
        binding.getBinding().setHandlerChain(chaine);
        return proxy;
    }
}
