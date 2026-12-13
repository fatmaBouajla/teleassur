package tn.teleassur.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

// Declaration de sinistre emise par le service SOAP
@XmlRootElement(name = "declarationSinistre")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeclarationSinistre {

    private String numeroDeclaration;
    private String numeroContrat;
    private String immatriculation;
    private String dateAccident;
    private double latitude;
    private double longitude;
    // MOYENNE ou GRAVE (calculee par le service telematique)
    private String gravite;
    private String dateEmission;
    private boolean priseEnCharge;
    // Pourcentage des dommages pris en charge par l'assureur
    private int tauxPriseEnCharge;

    public DeclarationSinistre() {
    }

    public DeclarationSinistre(String numeroDeclaration, String numeroContrat, String immatriculation,
                               String dateAccident, double latitude, double longitude, String gravite,
                               String dateEmission, boolean priseEnCharge, int tauxPriseEnCharge) {
        this.numeroDeclaration = numeroDeclaration;
        this.numeroContrat = numeroContrat;
        this.immatriculation = immatriculation;
        this.dateAccident = dateAccident;
        this.latitude = latitude;
        this.longitude = longitude;
        this.gravite = gravite;
        this.dateEmission = dateEmission;
        this.priseEnCharge = priseEnCharge;
        this.tauxPriseEnCharge = tauxPriseEnCharge;
    }

    public String getNumeroDeclaration() { return numeroDeclaration; }
    public void setNumeroDeclaration(String numeroDeclaration) { this.numeroDeclaration = numeroDeclaration; }
    public String getNumeroContrat() { return numeroContrat; }
    public void setNumeroContrat(String numeroContrat) { this.numeroContrat = numeroContrat; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public String getDateAccident() { return dateAccident; }
    public void setDateAccident(String dateAccident) { this.dateAccident = dateAccident; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public String getGravite() { return gravite; }
    public void setGravite(String gravite) { this.gravite = gravite; }
    public String getDateEmission() { return dateEmission; }
    public void setDateEmission(String dateEmission) { this.dateEmission = dateEmission; }
    public boolean isPriseEnCharge() { return priseEnCharge; }
    public void setPriseEnCharge(boolean priseEnCharge) { this.priseEnCharge = priseEnCharge; }
    public int getTauxPriseEnCharge() { return tauxPriseEnCharge; }
    public void setTauxPriseEnCharge(int tauxPriseEnCharge) { this.tauxPriseEnCharge = tauxPriseEnCharge; }
}
