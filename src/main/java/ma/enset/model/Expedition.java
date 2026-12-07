package ma.enset.model;

import ma.enset.aspects.SecuredBy;
import ma.enset.model.observer.ExpeditionObserver;
import ma.enset.model.troncon.Troncon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Expedition {
    private final String reference;
    private final Colis colis;
    private final List<Troncon> itineraire = new ArrayList<>();
    // Pattern State : une expédition commence toujours en Préparation
    private EtatExpedition etat = new EtatPreparation();
    // Pattern Observer : composants abonnés aux changements d'état
    private final List<ExpeditionObserver> observateurs = new ArrayList<>();

    public Expedition(String reference, Colis colis) {
        if (colis == null) {
            throw new IllegalArgumentException("Une expédition concerne obligatoirement un colis");
        }
        this.reference = reference;
        this.colis = colis;
    }

    // ===== Opérations déléguées à l'état courant =====
    public void ajouterTroncon(Troncon troncon) {
        etat.ajouterTroncon(this, troncon);
    }

    public void supprimerDernierTroncon() {
        etat.supprimerDernierTroncon(this);
    }

    @SecuredBy(roles = {"AGENT"})
    public void expedier() {
        etat.expedier(this);
    }

    @SecuredBy(roles = {"AGENT"})
    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    // ===== Itinéraire =====
    // Appelée uniquement par l'état Préparation
    void ajouterAuItineraire(Troncon troncon) {
        if (troncon == null) {
            throw new IllegalArgumentException("Le tronçon est obligatoire");
        }
        if (!itineraire.isEmpty()) {
            Site arriveePrecedente = itineraire.get(itineraire.size() - 1).getArrivee();
            if (!arriveePrecedente.equals(troncon.getDepart())) {
                throw new IllegalArgumentException("Tronçon refusé : il doit partir de " + arriveePrecedente.getCode()
                        + " (arrivée du tronçon précédent) et non de " + troncon.getDepart().getCode());
            }
        }
        itineraire.add(troncon);
    }

    // Appelée uniquement par l'état Préparation
    void retirerDuItineraire() {
        if (itineraire.isEmpty()) {
            throw new IllegalStateException("L'itinéraire est déjà vide");
        }
        itineraire.remove(itineraire.size() - 1);
    }

    // Un itinéraire est valide s'il a au moins un tronçon et si chaque tronçon part de l'arrivée du précédent
    public boolean isItineraireValide() {
        if (itineraire.isEmpty()) {
            return false;
        }
        for (int i = 1; i < itineraire.size(); i++) {
            if (!itineraire.get(i - 1).getArrivee().equals(itineraire.get(i).getDepart())) {
                return false;
            }
        }
        return true;
    }

    // Somme des coûts de tous les tronçons, options comprises
    public double estimerCout() {
        if (!isItineraireValide()) {
            throw new IllegalStateException("Estimation impossible : l'itinéraire n'est pas valide");
        }
        double total = 0;
        for (Troncon troncon : itineraire) {
            total += troncon.cout(colis.getPoidsKg());
        }
        return total;
    }

    // ===== Observer : abonnement et notification =====
    public void abonner(ExpeditionObserver observateur) {
        observateurs.add(observateur);
    }

    public void desabonner(ExpeditionObserver observateur) {
        observateurs.remove(observateur);
    }

    private void notifierObservateurs(String ancienEtat, String nouvelEtat) {
        for (ExpeditionObserver observateur : observateurs) {
            observateur.changementEtat(this, ancienEtat, nouvelEtat);
        }
    }

    // ===== État =====
    // Appelée uniquement par les états, après une transition autorisée
    void changerEtat(EtatExpedition nouvelEtat) {
        String ancienEtat = this.etat.getNom();
        this.etat = nouvelEtat;
        // Notification uniquement après un changement d'état réussi
        notifierObservateurs(ancienEtat, nouvelEtat.getNom());
    }

    public EtatExpedition getEtat() {
        return etat;
    }

    public String getReference() {
        return reference;
    }

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getItineraire() {
        return Collections.unmodifiableList(itineraire);
    }

    @Override
    public String toString() {
        return "Expedition{" + reference + ", " + colis + ", état=" + etat.getNom()
                + ", tronçons=" + itineraire.size() + "}";
    }
}