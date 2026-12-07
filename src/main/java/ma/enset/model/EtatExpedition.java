package ma.enset.model;

import ma.enset.model.troncon.Troncon;

// Pattern State : chaque état décide des opérations qu'il autorise
public interface EtatExpedition {
    void ajouterTroncon(Expedition expedition, Troncon troncon);

    void supprimerDernierTroncon(Expedition expedition);

    void expedier(Expedition expedition);

    void confirmerLivraison(Expedition expedition);

    String getNom();
}