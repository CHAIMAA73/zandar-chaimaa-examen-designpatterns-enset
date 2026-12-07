package ma.enset.model.tarif;

// Pattern Factory : centralise la création des politiques tarifaires.
// Le client demande une politique par son type, sans connaître les classes concrètes ni l'adaptateur.
public final class PolitiqueTarifaireFactory {

    private PolitiqueTarifaireFactory() {
    }

    public static PolitiqueTarifaire creer(TypePolitique type) {
        if (type == null) {
            throw new IllegalArgumentException("Le type de politique est obligatoire");
        }
        return switch (type) {
            case STANDARD -> new TarifStandard();
            case EXPRESS -> new TarifExpress();
            case ANCIEN_CALCULATEUR -> new AncienCalculateurAdapter(new AncienCalculateur());
        };
    }

    // Création à partir d'un nom (ex : valeur choisie dans une liste de l'interface graphique)
    public static PolitiqueTarifaire creer(String nom) {
        if (nom == null) {
            throw new IllegalArgumentException("Le nom de la politique est obligatoire");
        }
        return switch (nom.trim().toLowerCase()) {
            case "standard" -> creer(TypePolitique.STANDARD);
            case "express" -> creer(TypePolitique.EXPRESS);
            case "ancien", "ancien calculateur", "ancien calculateur (adapté)" -> creer(TypePolitique.ANCIEN_CALCULATEUR);
            default -> throw new IllegalArgumentException("Politique tarifaire inconnue : " + nom);
        };
    }
}