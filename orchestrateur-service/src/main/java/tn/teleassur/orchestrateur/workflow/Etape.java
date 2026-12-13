package tn.teleassur.orchestrateur.workflow;

// Resultat d'une etape du workflow : OK, IGNOREE ou ERREUR
public record Etape(String nom, String resultat, String message) {

    public static Etape ok(String nom, String message) {
        return new Etape(nom, "OK", message);
    }

    public static Etape ignoree(String nom, String message) {
        return new Etape(nom, "IGNOREE", message);
    }

    public static Etape erreur(String nom, String message) {
        return new Etape(nom, "ERREUR", message);
    }
}
