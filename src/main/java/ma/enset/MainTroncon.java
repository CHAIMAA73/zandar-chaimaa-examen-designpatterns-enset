package ma.enset;

import ma.enset.model.Site;
import ma.enset.model.TypeSite;
import ma.enset.model.tarif.AncienCalculateur;
import ma.enset.model.tarif.AncienCalculateurAdapter;
import ma.enset.model.tarif.TarifExpress;
import ma.enset.model.tarif.TarifStandard;
import ma.enset.model.troncon.ManutentionSpeciale;
import ma.enset.model.troncon.SuiviRenforce;
import ma.enset.model.troncon.Troncon;
import ma.enset.model.troncon.TronconSimple;

public class MainTroncon {
    public static void main(String[] args) {
        System.out.println("===== Étape 4 : Tronçons, politiques et options (Strategy + Decorator) =====");
        Site casa = new Site("CAS-D", "Dépôt Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB-T", "Centre de tri Rabat", TypeSite.CENTRE_DE_TRI);
        double poids = 4.5;

        System.out.println("\n--- 1. Remplacement de la politique tarifaire (Strategy) ---");
        Troncon troncon = new TronconSimple(casa, rabat, 90, new TarifStandard());
        afficher(troncon, poids);
        troncon.setPolitique(new TarifExpress());
        afficher(troncon, poids);
        troncon.setPolitique(new AncienCalculateurAdapter(new AncienCalculateur()));
        afficher(troncon, poids);

        System.out.println("\n--- 2. Options cumulables ajoutées dynamiquement (Decorator) ---");
        Troncon t = new TronconSimple(casa, rabat, 90, new TarifStandard());
        afficher(t, poids);
        t = new SuiviRenforce(t);
        afficher(t, poids);
        t = new ManutentionSpeciale(t);
        afficher(t, poids);
        t = new SuiviRenforce(t);
        afficher(t, poids);

        System.out.println("\n--- 3. Changement de politique sur un tronçon décoré : les options sont conservées ---");
        t.setPolitique(new TarifExpress());
        afficher(t, poids);

        System.out.println("\n--- 4. Validation ---");
        try {
            new TronconSimple(casa, rabat, 0, new TarifStandard());
        } catch (IllegalArgumentException e) {
            System.out.println("Distance nulle refusée : " + e.getMessage());
        }
    }

    private static void afficher(Troncon troncon, double poids) {
        System.out.printf("%s => %.2f DH%n", troncon.getDescription(), troncon.cout(poids));
    }
}