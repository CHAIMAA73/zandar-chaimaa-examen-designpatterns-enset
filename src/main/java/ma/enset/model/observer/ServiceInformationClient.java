package ma.enset.model.observer;

import ma.enset.model.Expedition;

public class ServiceInformationClient implements ExpeditionObserver {
    @Override
    public void changementEtat(Expedition expedition, String ancienEtat, String nouvelEtat) {
        System.out.println("   [Service client] Message au client : votre colis "
                + expedition.getColis().getReference() + " est maintenant \"" + nouvelEtat + "\"");
    }
}