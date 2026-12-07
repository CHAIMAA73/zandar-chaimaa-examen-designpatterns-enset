package ma.enset.model.troncon;

import ma.enset.model.Site;
import ma.enset.model.tarif.PolitiqueTarifaire;

// Pattern Decorator : décorateur abstrait qui ajoute une option payante à un tronçon
public abstract class OptionTroncon implements Troncon {
    protected final Troncon troncon;

    protected OptionTroncon(Troncon troncon) {
        this.troncon = troncon;
    }

    protected abstract double getSupplement();

    protected abstract String getNomOption();

    @Override
    public double cout(double poidsKg) {
        return troncon.cout(poidsKg) + getSupplement();
    }

    @Override
    public String getDescription() {
        return troncon.getDescription() + " + " + getNomOption() + " (" + getSupplement() + " DH)";
    }

    // Les autres méthodes sont déléguées au tronçon décoré
    @Override
    public Site getDepart() {
        return troncon.getDepart();
    }

    @Override
    public Site getArrivee() {
        return troncon.getArrivee();
    }

    @Override
    public double getDistanceKm() {
        return troncon.getDistanceKm();
    }

    @Override
    public PolitiqueTarifaire getPolitique() {
        return troncon.getPolitique();
    }

    @Override
    public void setPolitique(PolitiqueTarifaire politique) {
        troncon.setPolitique(politique);
    }

    @Override
    public String toString() {
        return getDescription();
    }
}