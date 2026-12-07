package ma.enset.model.troncon;

import ma.enset.model.Site;
import ma.enset.model.tarif.PolitiqueTarifaire;
import ma.enset.model.tarif.PolitiqueTarifaireFactory;
import ma.enset.model.tarif.TypePolitique;

// Pattern Builder : construit pas à pas un tronçon et ses options,
// puis applique les décorateurs dans build() (le client n'écrit plus new SuiviRenforce(new ...)).
public class TronconBuilder {
    private Site depart;
    private Site arrivee;
    private double distanceKm;
    private PolitiqueTarifaire politique = PolitiqueTarifaireFactory.creer(TypePolitique.STANDARD);
    private boolean suiviRenforce;
    private boolean manutentionSpeciale;

    public static TronconBuilder de(Site depart) {
        TronconBuilder builder = new TronconBuilder();
        builder.depart = depart;
        return builder;
    }

    public TronconBuilder vers(Site arrivee) {
        this.arrivee = arrivee;
        return this;
    }

    public TronconBuilder distance(double distanceKm) {
        this.distanceKm = distanceKm;
        return this;
    }

    public TronconBuilder politique(PolitiqueTarifaire politique) {
        this.politique = politique;
        return this;
    }

    public TronconBuilder politique(TypePolitique type) {
        this.politique = PolitiqueTarifaireFactory.creer(type);
        return this;
    }

    public TronconBuilder avecSuiviRenforce() {
        this.suiviRenforce = true;
        return this;
    }

    public TronconBuilder avecManutentionSpeciale() {
        this.manutentionSpeciale = true;
        return this;
    }

    public Troncon build() {
        // Les validations (sites, distance, politique) restent dans TronconSimple
        Troncon troncon = new TronconSimple(depart, arrivee, distanceKm, politique);
        if (suiviRenforce) {
            troncon = new SuiviRenforce(troncon);
        }
        if (manutentionSpeciale) {
            troncon = new ManutentionSpeciale(troncon);
        }
        return troncon;
    }
}