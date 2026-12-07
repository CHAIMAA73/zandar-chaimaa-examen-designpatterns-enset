package ma.enset.model.troncon;

import ma.enset.model.Site;
import ma.enset.model.tarif.PolitiqueTarifaire;

// Composant commun du pattern Decorator : un tronçon simple ou un tronçon décoré par des options
public interface Troncon {
    Site getDepart();

    Site getArrivee();

    double getDistanceKm();

    PolitiqueTarifaire getPolitique();

    // Remplacer la politique tarifaire sans modifier le code du tronçon (Strategy)
    void setPolitique(PolitiqueTarifaire politique);

    // Coût du tronçon en DH pour un poids donné, options comprises
    double cout(double poidsKg);

    String getDescription();
}