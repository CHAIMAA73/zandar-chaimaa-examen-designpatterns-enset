package ma.enset.model.troncon;

public class SuiviRenforce extends OptionTroncon {
    public SuiviRenforce(Troncon troncon) {
        super(troncon);
    }

    @Override
    protected double getSupplement() {
        return 3;
    }

    @Override
    protected String getNomOption() {
        return "Suivi renforcé";
    }
}