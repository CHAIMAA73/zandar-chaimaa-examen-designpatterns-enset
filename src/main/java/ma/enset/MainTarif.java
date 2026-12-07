package ma.enset;

import ma.enset.model.tarif.AncienCalculateur;
import ma.enset.model.tarif.AncienCalculateurAdapter;
import ma.enset.model.tarif.PolitiqueTarifaire;
import ma.enset.model.tarif.TarifExpress;
import ma.enset.model.tarif.TarifStandard;

import java.util.List;

public class MainTarif {
    public static void main(String[] args) {
        System.out.println("===== Étape 3 : Politiques tarifaires (Strategy + Adapter) =====");
        double poids = 4.5;     // kg
        double distance = 90;   // km
        System.out.println("Colis de " + poids + " kg sur " + distance + " km :");

        // Toutes les politiques sont manipulées à travers la même interface
        List<PolitiqueTarifaire> politiques = List.of(
                new TarifStandard(),
                new TarifExpress(),
                new AncienCalculateurAdapter(new AncienCalculateur()));
        for (PolitiqueTarifaire politique : politiques) {
            System.out.printf("  - %-28s : %.2f DH%n", politique.getNom(), politique.calculer(poids, distance));
        }

        System.out.println("\nVérification des formules :");
        System.out.printf("  Standard = 5 + 0,08 x 90 + 1,50 x 4,5 = %.2f DH%n", 5 + 0.08 * 90 + 1.50 * 4.5);
        System.out.printf("  Express  = 10 + 0,12 x 90 + 2 x 4,5   = %.2f DH%n", 10 + 0.12 * 90 + 2 * 4.5);

        System.out.println("\nAdapter : arrondi au gramme et conversion centimes -> DH :");
        AncienCalculateur ancien = new AncienCalculateur();
        PolitiqueTarifaire adapter = new AncienCalculateurAdapter(ancien);
        double poidsPrecis = 2.3456; // kg -> 2346 g après arrondi
        System.out.println("  Ancien calculateur (2346 g, 50 km) : " + ancien.prixCentimes(2346, 50) + " centimes");
        System.out.printf("  Adapter (%.4f kg, 50 km)          : %.2f DH%n", poidsPrecis, adapter.calculer(poidsPrecis, 50));
    }
}