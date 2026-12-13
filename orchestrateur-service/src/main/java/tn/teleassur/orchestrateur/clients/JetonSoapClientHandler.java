package tn.teleassur.orchestrateur.clients;

import jakarta.xml.soap.SOAPEnvelope;
import jakarta.xml.soap.SOAPException;
import jakarta.xml.soap.SOAPHeader;
import jakarta.xml.ws.handler.MessageContext;
import jakarta.xml.ws.handler.soap.SOAPHandler;
import jakarta.xml.ws.handler.soap.SOAPMessageContext;

import javax.xml.namespace.QName;
import java.util.Set;

// Handler client : ajoute le jeton dans l'en-tete de chaque requete SOAP sortante
public class JetonSoapClientHandler implements SOAPHandler<SOAPMessageContext> {

    private static final QName JETON = new QName("http://teleassur.tn/securite", "jeton", "sec");

    private final String jeton;

    public JetonSoapClientHandler(String jeton) {
        this.jeton = jeton;
    }

    @Override
    public boolean handleMessage(SOAPMessageContext context) {
        boolean sortant = (Boolean) context.get(MessageContext.MESSAGE_OUTBOUND_PROPERTY);
        if (!sortant) {
            return true;
        }
        try {
            SOAPEnvelope enveloppe = context.getMessage().getSOAPPart().getEnvelope();
            SOAPHeader header = enveloppe.getHeader() != null ? enveloppe.getHeader() : enveloppe.addHeader();
            header.addHeaderElement(JETON).addTextNode(jeton);
            return true;
        } catch (SOAPException e) {
            throw new IllegalStateException("Ajout du jeton SOAP impossible", e);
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
    public Set<QName> getHeaders() {
        return Set.of();
    }
}
