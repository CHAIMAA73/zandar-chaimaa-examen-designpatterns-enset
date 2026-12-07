package ma.enset;

import ma.enset.model.Colis;
import ma.enset.model.Expedition;
import ma.enset.model.Site;
import ma.enset.model.TypeSite;
import ma.enset.model.tarif.TarifStandard;
import ma.enset.model.troncon.TronconSimple;

public class MainAspects {
    public static void main(String[] args) {
        System.out.println("===== Étape 7 : Aspect de journalisation =====");
        Site casa = new Site("CAS-D", "Dépôt Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB-T", "Centre de tri Rabat", TypeSite.CENTRE_DE_TRI);
        Expedition expedition = new Expedition("EXP-001", new Colis("COL-001", 4.5));

        System.out.println("\n>> ajouterTroncon(CAS-D -> RAB-T)");
        expedition.ajouterTroncon(new TronconSimple(casa, rabat, 90, new TarifStandard()));

        System.out.println("\n>> estimerCout()");
        double cout = expedition.estimerCout();
        System.out.printf("Coût estimé : %.2f DH%n", cout);

        System.out.println("\n>> expedier()");
        expedition.expedier();

        System.out.println("\n>> expedier() une 2e fois (refusé)");
        try {
            expedition.expedier();
        } catch (IllegalStateException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
    }
}