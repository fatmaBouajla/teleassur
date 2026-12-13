package tn.teleassur.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

// Contrat d'assurance, serialise en XML (JAXB) dans les reponses SOAP
@XmlRootElement(name = "contratInfo")
@XmlAccessorType(XmlAccessType.FIELD)
public class ContratInfo {

    private String numeroContrat;
    private String cinAssure;
    private String nomAssure;
    private String immatriculation;
    // TOUS_RISQUES ou TIERS
    private String formule;
    private boolean garantieAssistance;
    // ACTIF ou SUSPENDU
    private String statut;
    private String dateFin;

    public ContratInfo() {
    }

    public ContratInfo(String numeroContrat, String cinAssure, String nomAssure, String immatriculation,
                       String formule, boolean garantieAssistance, String statut, String dateFin) {
        this.numeroContrat = numeroContrat;
        this.cinAssure = cinAssure;
        this.nomAssure = nomAssure;
        this.immatriculation = immatriculation;
        this.formule = formule;
        this.garantieAssistance = garantieAssistance;
        this.statut = statut;
        this.dateFin = dateFin;
    }

    public String getNumeroContrat() { return numeroContrat; }
    public void setNumeroContrat(String numeroContrat) { this.numeroContrat = numeroContrat; }
    public String getCinAssure() { return cinAssure; }
    public void setCinAssure(String cinAssure) { this.cinAssure = cinAssure; }
    public String getNomAssure() { return nomAssure; }
    public void setNomAssure(String nomAssure) { this.nomAssure = nomAssure; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public String getFormule() { return formule; }
    public void setFormule(String formule) { this.formule = formule; }
    public boolean isGarantieAssistance() { return garantieAssistance; }
    public void setGarantieAssistance(boolean garantieAssistance) { this.garantieAssistance = garantieAssistance; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getDateFin() { return dateFin; }
    public void setDateFin(String dateFin) { this.dateFin = dateFin; }
}
