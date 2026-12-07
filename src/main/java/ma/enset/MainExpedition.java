package ma.enset;

import ma.enset.model.Colis;
import ma.enset.model.Expedition;
import ma.enset.model.Site;
import ma.enset.model.TypeSite;
import ma.enset.model.tarif.TarifExpress;
import ma.enset.model.tarif.TarifStandard;
import ma.enset.model.troncon.SuiviRenforce;
import ma.enset.model.troncon.TronconSimple;

public class MainExpedition {
    public static void main(String[] args) {
        System.out.println("===== Étape 5 : Expédition, itinéraire et cycle de vie (State) =====");
        Site casa = new Site("CAS-D", "Dépôt Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB-T", "Centre de tri Rabat", TypeSite.CENTRE_DE_TRI);
        Site fes = new Site("FES-R", "Point relais Fès", TypeSite.POINT_RELAIS);

        Expedition expedition = new Expedition("EXP-001", new Colis("COL-001", 4.5));
        System.out.println("Création : " + expedition);

        System.out.println("\n--- 1. Itinéraire vide ---");
        executer("estimerCout()", () -> System.out.printf("Coût : %.2f DH%n", expedition.estimerCout()), expedition);
        executer("expedier()", expedition::expedier, expedition);

        System.out.println("\n--- 2. Construction de l'itinéraire (état Préparation) ---");
        executer("ajouter CAS-D -> RAB-T (Standard + Suivi renforcé)",
                () -> expedition.ajouterTroncon(new SuiviRenforce(new TronconSimple(casa, rabat, 90, new TarifStandard()))), expedition);
        executer("ajouter CAS-D -> FES-R (mauvais enchaînement)",
                () -> expedition.ajouterTroncon(new TronconSimple(casa, fes, 300, new TarifStandard())), expedition);
        executer("ajouter RAB-T -> FES-R (Express)",
                () -> expedition.ajouterTroncon(new TronconSimple(rabat, fes, 200, new TarifExpress())), expedition);
        System.out.println("Itinéraire valide : " + expedition.isItineraireValide());
        expedition.getItineraire().forEach(t -> System.out.println("   " + t));
        System.out.printf("Coût estimé : %.2f DH%n", expedition.estimerCout());

        System.out.println("\n--- 3. Transitions d'état ---");
        executer("confirmerLivraison() en Préparation", expedition::confirmerLivraison, expedition);
        executer("expedier()", expedition::expedier, expedition);
        executer("ajouter un tronçon en transit",
                () -> expedition.ajouterTroncon(new TronconSimple(fes, casa, 300, new TarifStandard())), expedition);
        executer("expedier() une 2e fois", expedition::expedier, expedition);
        executer("confirmerLivraison()", expedition::confirmerLivraison, expedition);
        executer("confirmerLivraison() une 2e fois", expedition::confirmerLivraison, expedition);
    }

    private static void executer(String action, Runnable operation, Expedition expedition) {
        try {
            operation.run();
            System.out.println("[OK]     " + action + " -> état : " + expedition.getEtat().getNom());
        } catch (RuntimeException e) {
            System.out.println("[REFUS]  " + action + " -> " + e.getMessage()
                    + " | état inchangé : " + expedition.getEtat().getNom());
        }
    }
}