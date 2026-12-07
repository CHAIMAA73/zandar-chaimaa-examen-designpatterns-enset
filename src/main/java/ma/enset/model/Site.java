package ma.enset.model;

import java.util.Objects;

public class Site {
    private final String code;
    private final String nom;
    private final TypeSite type;

    public Site(String code, String nom, TypeSite type) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Le code du site est obligatoire");
        }
        if (type == null) {
            throw new IllegalArgumentException("Le type du site est obligatoire");
        }
        this.code = code;
        this.nom = nom;
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public String getNom() {
        return nom;
    }

    public TypeSite getType() {
        return type;
    }

    // Deux sites sont identiques s'ils ont le même code
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Site site)) return false;
        return code.equals(site.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return nom + " (" + code + ", " + type + ")";
    }
}