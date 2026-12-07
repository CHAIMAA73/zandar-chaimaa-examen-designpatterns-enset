package ma.enset.model;

import ma.enset.model.troncon.Troncon;

public class EtatEnTransit implements EtatExpedition {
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
        expedition.changerEtat(new EtatLivree());
    }

    @Override
    public String getNom() {
        return "En transit";
    }
}