package ma.enset;

import ma.enset.model.Colis;
import ma.enset.model.Expedition;
import ma.enset.model.Site;
import ma.enset.model.TypeSite;
import ma.enset.model.observer.ServiceInformationClient;
import ma.enset.model.observer.TableauDeBord;
import ma.enset.model.tarif.TarifStandard;
import ma.enset.model.troncon.TronconSimple;

public class MainObserver {
    public static void main(String[] args) {
        System.out.println("===== Étape 6 : Notification des changements d'état (Observer) =====");
        Site casa = new Site("CAS-D", "Dépôt Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB-T", "Centre de tri Rabat", TypeSite.CENTRE_DE_TRI);

        TableauDeBord tableauDeBord = new TableauDeBord();
        ServiceInformationClient serviceClient = new ServiceInformationClient();

        Expedition exp1 = new Expedition("EXP-001", new Colis("COL-001", 4.5));
        exp1.ajouterTroncon(new TronconSimple(casa, rabat, 90, new TarifStandard()));
        exp1.abonner(tableauDeBord);
        exp1.abonner(serviceClient);

        System.out.println("\n--- 1. Deux composants abonnés ---");
        System.out.println(">> exp1.expedier()");
        exp1.expedier();

        System.out.println("\n--- 2. Appel refusé : aucune notification ---");
        System.out.println(">> exp1.expedier() une 2e fois");
        try {
            exp1.expedier();
        } catch (IllegalStateException e) {
            System.out.println("   Refusé : " + e.getMessage() + " (aucun abonné notifié)");
        }

        System.out.println("\n--- 3. Le service client se désabonne ---");
        exp1.desabonner(serviceClient);
        System.out.println(">> exp1.confirmerLivraison()");
        exp1.confirmerLivraison();

        System.out.println("\n--- 4. Le tableau de bord suit plusieurs expéditions ---");
        Expedition exp2 = new Expedition("EXP-002", new Colis("COL-002", 12));
        exp2.ajouterTroncon(new TronconSimple(casa, rabat, 90, new TarifStandard()));
        exp2.abonner(tableauDeBord);
        System.out.println(">> exp2.expedier()");
        exp2.expedier();

        System.out.println("\nStatistiques finales du tableau de bord : " + tableauDeBord.getCompteurs());
    }
}