package ma.enset.model;

import ma.enset.model.troncon.Troncon;

public class EtatPreparation implements EtatExpedition {
    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        // Seul l'état Préparation autorise la modification de l'itinéraire
        expedition.ajouterAuItineraire(troncon);
    }

    @Override
    public void supprimerDernierTroncon(Expedition expedition) {
        expedition.retirerDuItineraire();
    }

    @Override
    public void expedier(Expedition expedition) {
        if (!expedition.isItineraireValide()) {
            throw new IllegalStateException("Expédition refusée : l'itinéraire n'est pas valide");
        }
        expedition.changerEtat(new EtatEnTransit());
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("Livraison refusée : l'expédition est encore en " + getNom());
    }

    @Override
    public String getNom() {
        return "Préparation";
    }
}