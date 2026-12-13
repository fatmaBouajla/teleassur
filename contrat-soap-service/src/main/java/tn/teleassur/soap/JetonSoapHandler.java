package tn.teleassur.soap;

import jakarta.xml.soap.SOAPElement;
import jakarta.xml.soap.SOAPException;
import jakarta.xml.soap.SOAPFactory;
import jakarta.xml.soap.SOAPFault;
import jakarta.xml.soap.SOAPHeader;
import jakarta.xml.ws.handler.MessageContext;
import jakarta.xml.ws.handler.soap.SOAPHandler;
import jakarta.xml.ws.handler.soap.SOAPMessageContext;
import jakarta.xml.ws.soap.SOAPFaultException;

import javax.xml.namespace.QName;
import java.util.Iterator;
import java.util.Set;

// Handler serveur : refuse toute requete SOAP sans jeton valide dans l'en-tete
public class JetonSoapHandler implements SOAPHandler<SOAPMessageContext> {

    public static final QName JETON = new QName("http://teleassur.tn/securite", "jeton", "sec");

    private final String jetonAttendu;

    public JetonSoapHandler(String jetonAttendu) {
        this.jetonAttendu = jetonAttendu;
    }

    @Override
    public boolean handleMessage(SOAPMessageContext context) {
        boolean sortant = (Boolean) context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY);
        // Seuls les messages entrants (requetes) sont controles
        if (sortant) {
            return true;
        }
        try {
            SOAPHeader header = context.getMessage().getSOAPHeader();
            String jeton = null;
            if (header != null) {
                Iterator<?> elements = header.getChildElements(JETON);
                if (elements.hasNext()) {
                    jeton = ((SOAPElement) elements.next()).getTextContent().trim();
                }
            }
            // Jeton absent ou incorrect : faute SOAP "Client"
            if (!jetonAttendu.equals(jeton)) {
                SOAPFault fault = SOAPFactory.newInstance()
                        .createFault("Acces refuse : jeton SOAP absent ou invalide",
                                new QName("http://schemas.xmlsoap.org/soap/envelope/", "Client"));
                throw new SOAPFaultException(fault);
            }
            return true;
        } catch (SOAPException e) {
            throw new IllegalStateException("Lecture de l'en-tete SOAP impossible", e);
        }
    }

    @Override
    public boolean handleFault(SOAPMessageContext context) {
        return true;
    }

    @Override
    public void close(MessageContext context) {
    }

    @Override
    // Declare l'en-tete gere pour eviter l'erreur mustUnderstand
    public Set<QName> getHeaders() {
        return Set.of(JETON);
    }
}
