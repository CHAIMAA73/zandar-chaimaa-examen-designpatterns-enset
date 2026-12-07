package ma.enset;

import ma.enset.model.Colis;
import ma.enset.model.Site;
import ma.enset.model.TypeSite;

public class MainModele {
    public static void main(String[] args) {
        System.out.println("===== Étape 2 : Test du modèle de base (Site, Colis) =====");

        Site casa = new Site("CAS-D", "Dépôt Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB-T", "Centre de tri Rabat", TypeSite.CENTRE_DE_TRI);
        Site fes = new Site("FES-R", "Point relais Fès", TypeSite.POINT_RELAIS);
        System.out.println("Sites : " + casa + " | " + rabat + " | " + fes);

        Colis colis = new Colis("COL-001", 4.5);
        System.out.println("Colis : " + colis);

        System.out.println("\n--- Validations ---");
        try {
            new Colis("COL-002", 0);
        } catch (IllegalArgumentException e) {
            System.out.println("Poids nul refusé : " + e.getMessage());
        }
        try {
            new Colis("COL-003", -2);
        } catch (IllegalArgumentException e) {
            System.out.println("Poids négatif refusé : " + e.getMessage());
        }
        try {
            new Colis("", 3);
        } catch (IllegalArgumentException e) {
            System.out.println("Référence vide refusée : " + e.getMessage());
        }
        try {
            new Site("XX", "Site sans type", null);
        } catch (IllegalArgumentException e) {
            System.out.println("Site sans type refusé : " + e.getMessage());
        }
    }
}