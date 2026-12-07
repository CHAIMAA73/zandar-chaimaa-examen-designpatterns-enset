package ma.enset.model.troncon;

public class ManutentionSpeciale extends OptionTroncon {
    public ManutentionSpeciale(Troncon troncon) {
        super(troncon);
    }

    @Override
    protected double getSupplement() {
        return 7;
    }

    @Override
    protected String getNomOption() {
        return "Manutention spéciale";
    }
}