package ma.enset.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Pattern Singleton : un seul catalogue des sites du réseau logistique, partagé par toute l'application
public final class ReseauSites {
    private static ReseauSites instance;
    private final Map<String, Site> sites = new LinkedHashMap<>();

    // Constructeur privé : on ne peut pas créer un deuxième catalogue avec new
    private ReseauSites() {
        ajouter(new Site("CAS-D", "Dépôt Casablanca", TypeSite.DEPOT));
        ajouter(new Site("RAB-T", "Centre de tri Rabat", TypeSite.CENTRE_DE_TRI));
        ajouter(new Site("TNG-T", "Centre de tri Tanger", TypeSite.CENTRE_DE_TRI));
        ajouter(new Site("FES-R", "Point relais Fès", TypeSite.POINT_RELAIS));
        ajouter(new Site("MRK-R", "Point relais Marrakech", TypeSite.POINT_RELAIS));
    }

    public static synchronized ReseauSites getInstance() {
        if (instance == null) {
            instance = new ReseauSites();
        }
        return instance;
    }

    public void ajouter(Site site) {
        if (sites.containsKey(site.getCode())) {
            throw new IllegalArgumentException("Le site " + site.getCode() + " existe déjà dans le réseau");
        }
        sites.put(site.getCode(), site);
    }

    public Site trouver(String code) {
        Site site = sites.get(code);
        if (site == null) {
            throw new IllegalArgumentException("Site inconnu : " + code);
        }
        return site;
    }

    public List<Site> getSites() {
        return List.copyOf(sites.values());
    }

    public Map<String, Site> getSitesParCode() {
        return Collections.unmodifiableMap(sites);
    }
}