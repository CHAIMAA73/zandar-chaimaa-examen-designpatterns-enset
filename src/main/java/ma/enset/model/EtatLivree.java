package ma.enset.model;

import ma.enset.model.troncon.Troncon;

public class EtatLivree implements EtatExpedition {
    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        throw new IllegalStateException("Modification de l'itinéraire refusée : l'expédition est " + getNom());
    }

    @Override
    public void supprimerDernierTroncon(Expedition expedition) {
        throw new IllegalStateException("Modification de l'itinéraire refusée : l'expédition est " + getNom());
    }

    @Override
    public void expedier(Expedition expedition) {
        throw new IllegalStateException("Expédition refusée : le colis est déjà " + getNom());
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("Livraison refusée : le colis est déjà " + getNom());
    }

    @Override
    public String getNom() {
        return "Livrée";
    }
}