package ma.enset.model.observer;

import ma.enset.model.Expedition;

// Pattern Observer : tout composant abonné est notifié à chaque changement d'état réussi
public interface ExpeditionObserver {
    void changementEtat(Expedition expedition, String ancienEtat, String nouvelEtat);
}