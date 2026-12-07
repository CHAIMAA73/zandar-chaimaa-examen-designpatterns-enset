package ma.enset.ui;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ma.enset.aspects.SecurityContext;
import ma.enset.model.Colis;
import ma.enset.model.Expedition;
import ma.enset.model.Site;
import ma.enset.model.TypeSite;
import ma.enset.model.observer.ServiceInformationClient;
import ma.enset.model.observer.TableauDeBord;
import ma.enset.model.tarif.AncienCalculateur;
import ma.enset.model.tarif.AncienCalculateurAdapter;
import ma.enset.model.tarif.PolitiqueTarifaire;
import ma.enset.model.tarif.TarifExpress;
import ma.enset.model.tarif.TarifStandard;
import ma.enset.model.troncon.ManutentionSpeciale;
import ma.enset.model.troncon.SuiviRenforce;
import ma.enset.model.troncon.Troncon;
import ma.enset.model.troncon.TronconSimple;

import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExpeditionApp extends Application {
    private final List<Site> sites = List.of(
            new Site("CAS-D", "Dépôt Casablanca", TypeSite.DEPOT),
            new Site("RAB-T", "Centre de tri Rabat", TypeSite.CENTRE_DE_TRI),
            new Site("TNG-T", "Centre de tri Tanger", TypeSite.CENTRE_DE_TRI),
            new Site("FES-R", "Point relais Fès", TypeSite.POINT_RELAIS),
            new Site("MRK-R", "Point relais Marrakech", TypeSite.POINT_RELAIS));

    private final TableauDeBord tableauDeBord = new TableauDeBord();
    private final ServiceInformationClient serviceClient = new ServiceInformationClient();
    private Expedition expedition;
    private int compteurExpeditions = 0;

    // Connexion
    private final TextField usernameField = new TextField("agent1");
    private final PasswordField passwordField = new PasswordField();
    private final Label utilisateurLabel = new Label("Non connecté");

    // Expédition
    private final TextField referenceColisField = new TextField("COL-001");
    private final TextField poidsField = new TextField("4.5");
    private final Label expeditionLabel = new Label();

    // Tronçon
    private final ComboBox<Site> departCombo = new ComboBox<>(FXCollections.observableArrayList(sites));
    private final ComboBox<Site> arriveeCombo = new ComboBox<>(FXCollections.observableArrayList(sites));
    private final TextField distanceField = new TextField("90");
    private final ComboBox<String> politiqueCombo = new ComboBox<>(
            FXCollections.observableArrayList("Standard", "Express", "Ancien calculateur (adapté)"));
    private final CheckBox suiviCheck = new CheckBox("Suivi renforcé (+3 DH)");
    private final CheckBox manutentionCheck = new CheckBox("Manutention spéciale (+7 DH)");

    // Cycle de vie et indicateurs
    private final Label etapePreparation = new Label("Préparation");
    private final Label etapeTransit = new Label("En transit");
    private final Label etapeLivree = new Label("Livrée");
    private final Label coutValeur = new Label();
    private final Label tronconsValeur = new Label();
    private final Label poidsValeur = new Label();

    private final ListView<Troncon> itineraireList = new ListView<>();
    private final VBox notificationsBox = new VBox(8);
    private final Label aucuneNotification = new Label("Aucun changement d'état pour le moment");
    private final Label messageLabel = new Label();

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setTop(creerEntete());

        VBox gauche = creerColonneGauche();
        VBox centre = creerColonneCentre();
        VBox droite = creerColonneNotifications();
        HBox contenu = new HBox(18, gauche, centre, droite);
        contenu.setPadding(new Insets(18));
        HBox.setHgrow(centre, Priority.ALWAYS);
        root.setCenter(contenu);
        root.setBottom(creerBarreStatut());

        nouvelleExpedition();

        Scene scene = new Scene(root, 1400, 780);
        URL css = getClass().getResource("/ma/enset/ui/style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        stage.setTitle("Gestion des expéditions de colis - ENSET");
        stage.setMinWidth(1200);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
    }

    // ===== En-tête : titre et connexion (contrôle d'accès) =====
    private HBox creerEntete() {
        Label titre = new Label("Gestion des expéditions de colis");
        titre.getStyleClass().add("entete-titre");
        Label sousTitre = new Label("ENSET Mohammedia  ·  Design Patterns & Programmation Orientée Aspect");
        sousTitre.getStyleClass().add("entete-sous-titre");
        VBox blocTitre = new VBox(2, titre, sousTitre);

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);

        usernameField.setPromptText("Utilisateur");
        usernameField.setPrefWidth(120);
        passwordField.setPromptText("Mot de passe");
        passwordField.setText("1234");
        passwordField.setPrefWidth(110);

        Button connecterButton = bouton("Se connecter", "bouton-clair");
        connecterButton.setOnAction(e -> {
            try {
                SecurityContext.authentifier(usernameField.getText().trim(), passwordField.getText());
                afficherMessage("Connexion réussie : " + SecurityContext.getUtilisateurCourant(), false);
            } catch (RuntimeException ex) {
                afficherMessage(ex.getMessage(), true);
            }
            rafraichirUtilisateur();
        });
        Button deconnecterButton = bouton("Se déconnecter", "bouton-contour-blanc");
        deconnecterButton.setOnAction(e -> {
            SecurityContext.deconnecter();
            afficherMessage("Utilisateur déconnecté", false);
            rafraichirUtilisateur();
        });

        utilisateurLabel.getStyleClass().addAll("badge-utilisateur", "badge-deconnecte");

        HBox entete = new HBox(10, blocTitre, espace, usernameField, passwordField,
                connecterButton, deconnecterButton, utilisateurLabel);
        entete.setAlignment(Pos.CENTER_LEFT);
        entete.getStyleClass().add("entete");
        return entete;
    }

    // ===== Colonne gauche : expédition et ajout de tronçon =====
    private VBox creerColonneGauche() {
        GridPane expeditionGrid = grille();
        expeditionGrid.addRow(0, libelle("Référence colis"), referenceColisField);
        expeditionGrid.addRow(1, libelle("Poids (kg)"), poidsField);
        Button nouvelleButton = bouton("＋  Nouvelle expédition", "bouton-primaire");
        nouvelleButton.setMaxWidth(Double.MAX_VALUE);
        nouvelleButton.setOnAction(e -> nouvelleExpedition());
        VBox carteExpedition = carte("1", "Expédition", expeditionGrid, nouvelleButton);

        departCombo.setValue(sites.get(0));
        arriveeCombo.setValue(sites.get(1));
        politiqueCombo.setValue("Standard");
        departCombo.setMaxWidth(Double.MAX_VALUE);
        arriveeCombo.setMaxWidth(Double.MAX_VALUE);
        politiqueCombo.setMaxWidth(Double.MAX_VALUE);

        GridPane tronconGrid = grille();
        tronconGrid.addRow(0, libelle("Départ"), departCombo);
        tronconGrid.addRow(1, libelle("Arrivée"), arriveeCombo);
        tronconGrid.addRow(2, libelle("Distance (km)"), distanceField);
        tronconGrid.addRow(3, libelle("Politique"), politiqueCombo);

        Label optionsLabel = libelle("Options (Decorator)");
        VBox options = new VBox(8, optionsLabel, suiviCheck, manutentionCheck);

        Button ajouterButton = bouton("Ajouter le tronçon", "bouton-primaire");
        ajouterButton.setOnAction(e -> ajouterTroncon());
        Button supprimerButton = bouton("Supprimer le dernier", "bouton-contour");
        supprimerButton.setOnAction(e -> executer("Dernier tronçon supprimé", () -> expedition.supprimerDernierTroncon()));
        HBox actions = new HBox(10, ajouterButton, supprimerButton);

        VBox carteTroncon = carte("2", "Ajouter un tronçon", tronconGrid, separateur(), options, actions);

        VBox colonne = new VBox(18, carteExpedition, carteTroncon);
        colonne.setPrefWidth(400);
        colonne.setMinWidth(380);
        return colonne;
    }

    // ===== Colonne centrale : cycle de vie, indicateurs, itinéraire et actions =====
    private VBox creerColonneCentre() {
        expeditionLabel.getStyleClass().add("libelle");

        Label fleche1 = new Label("›");
        Label fleche2 = new Label("›");
        fleche1.getStyleClass().add("fleche-etape");
        fleche2.getStyleClass().add("fleche-etape");
        HBox cycleDeVie = new HBox(10, etapePreparation, fleche1, etapeTransit, fleche2, etapeLivree);
        cycleDeVie.setAlignment(Pos.CENTER_LEFT);

        HBox indicateurs = new HBox(12,
                indicateur(coutValeur, "Coût estimé", true),
                indicateur(tronconsValeur, "Tronçons", false),
                indicateur(poidsValeur, "Poids du colis", false));

        itineraireList.getStyleClass().add("liste-itineraire");
        Label vide = new Label("Aucun tronçon : ajoutez le premier tronçon de l'itinéraire");
        vide.getStyleClass().add("vide");
        itineraireList.setPlaceholder(vide);
        itineraireList.setCellFactory(liste -> new TronconCell());
        VBox.setVgrow(itineraireList, Priority.ALWAYS);

        Button estimerButton = bouton("Estimer le coût", "bouton-contour");
        estimerButton.setOnAction(e -> {
            try {
                double cout = expedition.estimerCout();
                afficherMessage(String.format("Coût estimé de %s : %.2f DH", expedition.getReference(), cout), false);
            } catch (RuntimeException ex) {
                afficherMessage(ex.getMessage(), true);
            }
            rafraichir();
        });
        Button expedierButton = bouton("Expédier", "bouton-alerte");
        expedierButton.setOnAction(e -> executer("Colis expédié : l'expédition est en transit", () -> expedition.expedier()));
        Button livrerButton = bouton("✔  Confirmer la livraison", "bouton-succes");
        livrerButton.setOnAction(e -> executer("Livraison confirmée", () -> expedition.confirmerLivraison()));
        HBox actions = new HBox(10, estimerButton, expedierButton, livrerButton);

        Label itineraireTitre = libelle("Itinéraire");
        VBox carte = carte("3", "Itinéraire et cycle de vie", expeditionLabel, cycleDeVie, indicateurs,
                separateur(), itineraireTitre, itineraireList, actions);
        VBox.setVgrow(carte, Priority.ALWAYS);
        return new VBox(carte);
    }

    // ===== Colonne droite : notifications reçues par les abonnés (Observer) =====
    private VBox creerColonneNotifications() {
        aucuneNotification.getStyleClass().add("vide");
        aucuneNotification.setWrapText(true);
        notificationsBox.getChildren().add(aucuneNotification);
        ScrollPane scroll = new ScrollPane(notificationsBox);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("notifications-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox carte = carte("4", "Notifications (Observer)", scroll);
        VBox.setVgrow(carte, Priority.ALWAYS);
        VBox colonne = new VBox(carte);
        colonne.setPrefWidth(340);
        colonne.setMinWidth(320);
        return colonne;
    }

    private HBox creerBarreStatut() {
        HBox barre = new HBox(messageLabel);
        barre.setAlignment(Pos.CENTER_LEFT);
        barre.getStyleClass().add("barre-statut");
        return barre;
    }

    // ===== Actions =====
    private void nouvelleExpedition() {
        try {
            Colis colis = new Colis(referenceColisField.getText().trim(), Double.parseDouble(poidsField.getText().trim()));
            compteurExpeditions++;
            expedition = new Expedition(String.format("EXP-%03d", compteurExpeditions), colis);
            expedition.abonner(tableauDeBord);
            expedition.abonner(serviceClient);
            // Abonné graphique : chaque changement d'état ajoute une notification
            expedition.abonner((exp, ancienEtat, nouvelEtat) -> ajouterNotification(exp, ancienEtat, nouvelEtat));
            afficherMessage("Nouvelle expédition " + expedition.getReference() + " créée en Préparation", false);
        } catch (NumberFormatException ex) {
            afficherMessage("Le poids doit être un nombre (ex : 4.5)", true);
        } catch (RuntimeException ex) {
            afficherMessage(ex.getMessage(), true);
        }
        rafraichir();
    }

    private void ajouterTroncon() {
        try {
            double distance = Double.parseDouble(distanceField.getText().trim());
            Troncon troncon = new TronconSimple(departCombo.getValue(), arriveeCombo.getValue(), distance, politiqueChoisie());
            // Pattern Decorator : les options cochées enveloppent le tronçon
            if (suiviCheck.isSelected()) {
                troncon = new SuiviRenforce(troncon);
            }
            if (manutentionCheck.isSelected()) {
                troncon = new ManutentionSpeciale(troncon);
            }
            Troncon tronconFinal = troncon;
            executer("Tronçon ajouté à l'itinéraire", () -> expedition.ajouterTroncon(tronconFinal));
        } catch (NumberFormatException ex) {
            afficherMessage("La distance doit être un nombre (ex : 90)", true);
        } catch (RuntimeException ex) {
            afficherMessage(ex.getMessage(), true);
        }
    }

    // Pattern Strategy : choix de la politique tarifaire
    private PolitiqueTarifaire politiqueChoisie() {
        return switch (politiqueCombo.getValue()) {
            case "Express" -> new TarifExpress();
            case "Ancien calculateur (adapté)" -> new AncienCalculateurAdapter(new AncienCalculateur());
            default -> new TarifStandard();
        };
    }

    // Exécute une opération du modèle : en cas de refus (état ou sécurité), l'état reste inchangé
    private void executer(String succes, Runnable operation) {
        try {
            operation.run();
            afficherMessage(succes, false);
        } catch (RuntimeException ex) {
            afficherMessage("Refusé : " + ex.getMessage(), true);
        }
        rafraichir();
    }

    private void ajouterNotification(Expedition exp, String ancienEtat, String nouvelEtat) {
        notificationsBox.getChildren().remove(aucuneNotification);
        Label titre = new Label(exp.getReference() + "  ·  " + nouvelEtat);
        titre.getStyleClass().add("notification-titre");
        Label heure = new Label(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        heure.getStyleClass().add("notification-heure");
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox ligneTitre = new HBox(titre, espace, heure);

        Label texte = new Label("État : " + ancienEtat + " → " + nouvelEtat
                + "\nClient informé : votre colis " + exp.getColis().getReference() + " est « " + nouvelEtat + " »"
                + "\nTableau de bord : " + tableauDeBord.getCompteurs());
        texte.setWrapText(true);
        texte.getStyleClass().add("notification-texte");

        VBox notification = new VBox(6, ligneTitre, texte);
        notification.getStyleClass().add("notification");
        notification.getStyleClass().add("Livrée".equals(nouvelEtat) ? "notification-livree" : "notification-transit");
        notificationsBox.getChildren().add(0, notification);
    }

    // ===== Rafraîchissement de l'affichage =====
    private void rafraichir() {
        if (expedition == null) {
            return;
        }
        expeditionLabel.setText(expedition.getReference() + "  ·  Colis " + expedition.getColis().getReference());
        itineraireList.getItems().setAll(expedition.getItineraire());
        tronconsValeur.setText(String.valueOf(expedition.getItineraire().size()));
        poidsValeur.setText(String.format("%.2f kg", expedition.getColis().getPoidsKg()));
        if (expedition.isItineraireValide()) {
            coutValeur.setText(String.format("%.2f DH", expedition.estimerCout()));
        } else {
            coutValeur.setText("—");
        }

        String etat = expedition.getEtat().getNom();
        int position = switch (etat) {
            case "En transit" -> 1;
            case "Livrée" -> 2;
            default -> 0;
        };
        String classeActive = switch (position) {
            case 1 -> "etape-active-transit";
            case 2 -> "etape-active-livree";
            default -> "etape-active-preparation";
        };
        Label[] etapes = {etapePreparation, etapeTransit, etapeLivree};
        for (int i = 0; i < etapes.length; i++) {
            etapes[i].getStyleClass().setAll("label", "etape");
            if (i < position) {
                etapes[i].getStyleClass().add("etape-faite");
            } else if (i == position) {
                etapes[i].getStyleClass().add(classeActive);
            }
        }
    }

    private void rafraichirUtilisateur() {
        String utilisateur = SecurityContext.getUtilisateurCourant();
        utilisateurLabel.getStyleClass().setAll("label", "badge-utilisateur");
        if (utilisateur == null) {
            utilisateurLabel.setText("Non connecté");
            utilisateurLabel.getStyleClass().add("badge-deconnecte");
        } else if (SecurityContext.aLeRole("AGENT")) {
            utilisateurLabel.setText("● " + utilisateur);
            utilisateurLabel.getStyleClass().add("badge-agent");
        } else {
            utilisateurLabel.setText("● " + utilisateur);
            utilisateurLabel.getStyleClass().add("badge-client");
        }
    }

    private void afficherMessage(String message, boolean erreur) {
        messageLabel.setText((erreur ? "✖  " : "✔  ") + message);
        messageLabel.getStyleClass().setAll("label", erreur ? "message-erreur" : "message-ok");
    }

    // ===== Petits composants réutilisables =====
    private VBox carte(String numero, String titre, Node... contenu) {
        Label numeroLabel = new Label(numero);
        numeroLabel.getStyleClass().add("carte-numero");
        Label titreLabel = new Label(titre);
        titreLabel.getStyleClass().add("carte-titre");
        HBox entete = new HBox(10, numeroLabel, titreLabel);
        entete.setAlignment(Pos.CENTER_LEFT);
        VBox carte = new VBox(14, entete);
        carte.getChildren().addAll(contenu);
        carte.getStyleClass().add("carte");
        return carte;
    }

    private VBox indicateur(Label valeur, String libelle, boolean principal) {
        valeur.getStyleClass().add("indicateur-valeur");
        Label libelleLabel = new Label(libelle);
        libelleLabel.getStyleClass().add("indicateur-libelle");
        VBox boite = new VBox(2, valeur, libelleLabel);
        boite.getStyleClass().add("indicateur");
        if (principal) {
            boite.getStyleClass().add("indicateur-cout");
        }
        boite.setMinWidth(150);
        HBox.setHgrow(boite, Priority.ALWAYS);
        boite.setMaxWidth(Double.MAX_VALUE);
        return boite;
    }

    private GridPane grille() {
        GridPane grille = new GridPane();
        grille.setHgap(12);
        grille.setVgap(10);
        return grille;
    }

    private Label libelle(String texte) {
        Label label = new Label(texte);
        label.getStyleClass().add("libelle");
        label.setMinWidth(100);
        return label;
    }

    private Region separateur() {
        Region ligne = new Region();
        ligne.getStyleClass().add("separateur");
        return ligne;
    }

    private Button bouton(String texte, String style) {
        Button bouton = new Button(texte);
        bouton.getStyleClass().addAll("bouton", style);
        return bouton;
    }

    // Cellule personnalisée de l'itinéraire : numéro, trajet, détails et coût du tronçon
    private class TronconCell extends ListCell<Troncon> {
        @Override
        protected void updateItem(Troncon troncon, boolean empty) {
            super.updateItem(troncon, empty);
            if (empty || troncon == null) {
                setText(null);
                setGraphic(null);
                return;
            }
            Label numero = new Label(String.valueOf(getIndex() + 1));
            numero.getStyleClass().add("troncon-numero");
            Label trajet = new Label(troncon.getDepart().getNom() + "  →  " + troncon.getArrivee().getNom());
            trajet.getStyleClass().add("troncon-trajet");
            Label details = new Label(troncon.getDescription());
            details.getStyleClass().add("troncon-details");
            details.setWrapText(true);
            VBox texte = new VBox(3, trajet, details);
            HBox.setHgrow(texte, Priority.ALWAYS);
            Label prix = new Label(String.format("%.2f DH", troncon.cout(expedition.getColis().getPoidsKg())));
            prix.getStyleClass().add("troncon-prix");
            prix.setMinWidth(Region.USE_PREF_SIZE);
            HBox ligne = new HBox(12, numero, texte, prix);
            ligne.setAlignment(Pos.CENTER_LEFT);
            ligne.getStyleClass().add("troncon");
            setText(null);
            setGraphic(ligne);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}