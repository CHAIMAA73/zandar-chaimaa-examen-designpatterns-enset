package ma.enset.model.observer;

import ma.enset.model.Expedition;

import java.util.LinkedHashMap;
import java.util.Map;

public class TableauDeBord implements ExpeditionObserver {
    // Nombre de changements reçus par état d'arrivée
    private final Map<String, Integer> compteurs = new LinkedHashMap<>();

    @Override
    public void changementEtat(Expedition expedition, String ancienEtat, String nouvelEtat) {
        compteurs.merge(nouvelEtat, 1, Integer::sum);
        System.out.println("   [Tableau de bord] " + expedition.getReference() + " : " + ancienEtat
                + " -> " + nouvelEtat + " | statistiques : " + compteurs);
    }

    public Map<String, Integer> getCompteurs() {
        return compteurs;
    }
}