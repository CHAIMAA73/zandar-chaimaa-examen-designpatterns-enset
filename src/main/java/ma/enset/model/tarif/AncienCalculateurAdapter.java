package ma.enset.model.tarif;

// Pattern Adapter : rend l'ancien calculateur utilisable comme une politique tarifaire ordinaire
public class AncienCalculateurAdapter implements PolitiqueTarifaire {
    private final AncienCalculateur ancienCalculateur;

    public AncienCalculateurAdapter(AncienCalculateur ancienCalculateur) {
        this.ancienCalculateur = ancienCalculateur;
    }

    @Override
    public double calculer(double poidsKg, double distanceKm) {
        // kg -> grammes, arrondi au gramme le plus proche
        int poidsGrammes = (int) Math.round(poidsKg * 1000);
        long centimes = ancienCalculateur.prixCentimes(poidsGrammes, distanceKm);
        // centimes -> DH
        return centimes / 100.0;
    }

    @Override
    public String getNom() {
        return "Ancien calculateur (adapté)";
    }
}