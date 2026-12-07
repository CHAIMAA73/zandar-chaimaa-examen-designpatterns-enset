package ma.enset.model.troncon;

import ma.enset.model.Site;
import ma.enset.model.tarif.PolitiqueTarifaire;

public class TronconSimple implements Troncon {
    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politique;

    public TronconSimple(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politique) {
        if (depart == null || arrivee == null) {
            throw new IllegalArgumentException("Un tronçon doit avoir un site de départ et un site d'arrivée");
        }
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive (reçu : " + distanceKm + " km)");
        }
        if (politique == null) {
            throw new IllegalArgumentException("Une politique tarifaire est obligatoire");
        }
        this.depart = depart;
        this.arrivee = arrivee;
        this.distanceKm = distanceKm;
        this.politique = politique;
    }

    @Override
    public Site getDepart() {
        return depart;
    }

    @Override
    public Site getArrivee() {
        return arrivee;
    }

    @Override
    public double getDistanceKm() {
        return distanceKm;
    }

    @Override
    public PolitiqueTarifaire getPolitique() {
        return politique;
    }

    @Override
    public void setPolitique(PolitiqueTarifaire politique) {
        if (politique == null) {
            throw new IllegalArgumentException("Une politique tarifaire est obligatoire");
        }
        this.politique = politique;
    }

    @Override
    public double cout(double poidsKg) {
        // Le tronçon délègue le calcul à sa politique tarifaire
        return politique.calculer(poidsKg, distanceKm);
    }

    @Override
    public String getDescription() {
        return depart.getCode() + " -> " + arrivee.getCode() + " (" + distanceKm + " km, tarif " + politique.getNom() + ")";
    }

    @Override
    public String toString() {
        return getDescription();
    }
}