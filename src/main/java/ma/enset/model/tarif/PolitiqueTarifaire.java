package ma.enset.model.tarif;

// Pattern Strategy : interface commune à toutes les politiques tarifaires
public interface PolitiqueTarifaire {
    // Retourne le coût en DH pour un poids (kg) et une distance (km)
    double calculer(double poidsKg, double distanceKm);

    String getNom();
}
