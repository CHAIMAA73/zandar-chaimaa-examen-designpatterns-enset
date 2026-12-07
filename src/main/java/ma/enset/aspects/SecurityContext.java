package ma.enset.aspects;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Contexte de sécurité : utilisateurs enregistrés et utilisateur actuellement connecté
public class SecurityContext {
    private static final Map<String, String> motsDePasse = new HashMap<>();
    private static final Map<String, List<String>> roles = new HashMap<>();
    private static String utilisateurCourant;

    static {
        ajouterUtilisateur("agent1", "1234", "AGENT");
        ajouterUtilisateur("client1", "1234", "CLIENT");
    }

    private SecurityContext() {
    }

    public static void ajouterUtilisateur(String username, String motDePasse, String... rolesUtilisateur) {
        motsDePasse.put(username, motDePasse);
        roles.put(username, Arrays.asList(rolesUtilisateur));
    }

    public static void authentifier(String username, String motDePasse) {
        if (!motDePasse.equals(motsDePasse.get(username))) {
            utilisateurCourant = null;
            throw new SecurityException("Authentification échouée pour " + username);
        }
        utilisateurCourant = username;
        System.out.println("[SÉCURITÉ] " + username + " connecté avec les rôles " + roles.get(username));
    }

    public static void deconnecter() {
        System.out.println("[SÉCURITÉ] " + utilisateurCourant + " déconnecté");
        utilisateurCourant = null;
    }

    public static String getUtilisateurCourant() {
        return utilisateurCourant;
    }

    public static boolean aLeRole(String role) {
        return utilisateurCourant != null && roles.get(utilisateurCourant).contains(role);
    }
}