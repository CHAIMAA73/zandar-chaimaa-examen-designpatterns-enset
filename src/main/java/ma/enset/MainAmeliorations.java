package ma.enset;

import ma.enset.aspects.SecurityContext;
import ma.enset.model.Colis;
import ma.enset.model.Expedition;
import ma.enset.model.ReseauSites;
import ma.enset.model.Site;
import ma.enset.model.observer.TableauDeBord;
import ma.enset.model.tarif.PolitiqueTarifaire;
import ma.enset.model.tarif.PolitiqueTarifaireFactory;
import ma.enset.model.tarif.TypePolitique;
import ma.enset.model.troncon.Troncon;
import ma.enset.model.troncon.TronconBuilder;

public class MainAmeliorations {
    public static void main(String[] args) {
        System.out.println("===== 1. Singleton : catalogue unique des sites =====");
        ReseauSites reseau1 = ReseauSites.getInstance();
        ReseauSites reseau2 = ReseauSites.getInstance();
        System.out.println("Même instance ? " + (reseau1 == reseau2));
        reseau1.getSites().forEach(site -> System.out.println("  " + site));
        executer("Ajout d'un site en double (CAS-D)", () -> reseau2.ajouter(reseau2.trouver("CAS-D")));

        System.out.println();
        System.out.println("===== 2. Factory : création des politiques tarifaires =====");
        for (TypePolitique type : TypePolitique.values()) {
            PolitiqueTarifaire politique = PolitiqueTarifaireFactory.creer(type);
            System.out.printf("  %-20s -> %-30s 4,5 kg / 90 km = %.2f DH%n",
                    type, politique.getNom(), politique.calculer(4.5, 90));
        }
        executer("Politique inconnue (\"Economique\")", () -> PolitiqueTarifaireFactory.creer("Economique"));

        System.out.println();
        System.out.println("===== 3. Builder : construction des tronçons avec options =====");
        Site casablanca = reseau1.trouver("CAS-D");
        Site rabat = reseau1.trouver("RAB-T");
        Site fes = reseau1.trouver("FES-R");
        Troncon troncon1 = TronconBuilder.de(casablanca).vers(rabat).distance(90)
                .politique(TypePolitique.STANDARD).avecSuiviRenforce().build();
        Troncon troncon2 = TronconBuilder.de(rabat).vers(fes).distance(200)
                .politique(TypePolitique.EXPRESS).build();
        System.out.printf("  %s => %.2f DH%n", troncon1.getDescription(), troncon1.cout(4.5));
        System.out.printf("  %s => %.2f DH%n", troncon2.getDescription(), troncon2.cout(4.5));
        executer("Tronçon sans distance", () -> TronconBuilder.de(casablanca).vers(rabat).build());

        System.out.println();
        System.out.println("===== 4. Les nouveaux patterns avec le modèle existant =====");
        Expedition expedition = new Expedition("EXP-100", new Colis("COL-100", 4.5));
        expedition.abonner(new TableauDeBord());
        expedition.ajouterTroncon(troncon1);
        expedition.ajouterTroncon(troncon2);
        System.out.printf("  Coût estimé de %s : %.2f DH%n", expedition.getReference(), expedition.estimerCout());
        SecurityContext.authentifier("agent1", "1234");
        expedition.expedier();
        expedition.confirmerLivraison();
        System.out.println("  État final : " + expedition.getEtat().getNom());
        SecurityContext.deconnecter();
    }

    private static void executer(String titre, Runnable action) {
        try {
            action.run();
            System.out.println("  " + titre + " : accepté");
        } catch (RuntimeException e) {
            System.out.println("  " + titre + " : refusé -> " + e.getMessage());
        }
    }
}