package ma.enset;

import ma.enset.aspects.SecurityContext;
import ma.enset.model.Colis;
import ma.enset.model.Expedition;
import ma.enset.model.Site;
import ma.enset.model.TypeSite;
import ma.enset.model.observer.ServiceInformationClient;
import ma.enset.model.tarif.TarifStandard;
import ma.enset.model.troncon.TronconSimple;

public class MainSecurite {
    public static void main(String[] args) {
        System.out.println("===== Étape 8 : Aspect de contrôle d'accès (rôle AGENT) =====");
        Site casa = new Site("CAS-D", "Dépôt Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB-T", "Centre de tri Rabat", TypeSite.CENTRE_DE_TRI);
        Expedition expedition = new Expedition("EXP-001", new Colis("COL-001", 4.5));
        expedition.ajouterTroncon(new TronconSimple(casa, rabat, 90, new TarifStandard()));
        expedition.abonner(new ServiceInformationClient());

        System.out.println("\n--- 1. Sans authentification ---");
        executer("expedier()", expedition::expedier, expedition);

        System.out.println("\n--- 2. Utilisateur client1 (rôle CLIENT) ---");
        SecurityContext.authentifier("client1", "1234");
        executer("expedier()", expedition::expedier, expedition);

        System.out.println("\n--- 3. Utilisateur agent1 (rôle AGENT) ---");
        SecurityContext.authentifier("agent1", "1234");
        executer("expedier()", expedition::expedier, expedition);

        System.out.println("\n--- 4. client1 tente de confirmer la livraison ---");
        SecurityContext.authentifier("client1", "1234");
        executer("confirmerLivraison()", expedition::confirmerLivraison, expedition);

        System.out.println("\n--- 5. agent1 confirme la livraison ---");
        SecurityContext.authentifier("agent1", "1234");
        executer("confirmerLivraison()", expedition::confirmerLivraison, expedition);
    }

    private static void executer(String action, Runnable operation, Expedition expedition) {
        try {
            operation.run();
            System.out.println("==> [AUTORISÉ] " + action + " | état : " + expedition.getEtat().getNom());
        } catch (RuntimeException e) {
            System.out.println("==> [REFUSÉ] " + e.getMessage() + " | état inchangé : " + expedition.getEtat().getNom());
        }
    }
}