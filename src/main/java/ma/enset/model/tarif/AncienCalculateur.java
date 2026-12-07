package ma.enset.model.tarif;

// Ancien calculateur existant : on ne le modifie pas.
// Il travaille en grammes et retourne un montant en centimes de dirham.
public class AncienCalculateur {
    public long prixCentimes(int poidsGrammes, double distanceKm) {
        return Math.round(800 + 10 * distanceKm + 0.12 * poidsGrammes);
    }
}