package ma.enset.ui;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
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
    private final Label utilisateurLabel = new Label("Aucun utilisateur connecté");

    // Expédition
    private final TextField referenceColisField = new TextField("COL-001");
    private final TextField poidsField = new TextField("4.5");
    private final Label expeditionLabel = new Label();
    private final Label etatLabel = new Label();
    private final Label coutLabel = new Label();

    // Tronçon
    private final ComboBox<Site> departCombo = new ComboBox<>(FXCollections.observableArrayList(sites));
    private final ComboBox<Site> arriveeCombo = new ComboBox<>(FXCollections.observableArrayList(sites));
    private final TextField distanceField = new TextField("90");
    private final ComboBox<String> politiqueCombo = new ComboBox<>(
            FXCollections.observableArrayList("Standard", "Express", "Ancien calculateur (adapté)"));
    private final CheckBox suiviCheck = new CheckBox("Suivi renforcé (+3 DH)");
    private final CheckBox manutentionCheck = new CheckBox("Manutention spéciale (+7 DH)");

    private final ListView<String> itineraireList = new ListView<>();
    private final TextArea notificationsArea = new TextArea();
    private final Label messageLabel = new Label();

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));
        root.setTop(creerBarreConnexion());
        root.setLeft(creerFormulaires());
        root.setCenter(creerZoneItineraire());
        root.setRight(creerZoneNotifications());
        root.setBottom(messageLabel);
        BorderPane.setMargin(messageLabel, new Insets(10, 0, 0, 0));

        nouvelleExpedition();

        stage.setTitle("Gestion des expéditions de colis - ENSET");
        stage.setScene(new Scene(root, 1250, 620));
        stage.show();
    }

    // ===== Barre de connexion (contrôle d'accès) =====
    private HBox creerBarreConnexion() {
        passwordField.setText("1234");
        passwordField.setPrefWidth(90);
        usernameField.setPrefWidth(110);
        Button connecterButton = new Button("Se connecter");
        connecterButton.setOnAction(e -> {
            try {
                SecurityContext.authentifier(usernameField.getText().trim(), passwordField.getText());
                utilisateurLabel.setText("Connecté : " + SecurityContext.getUtilisateurCourant());
                utilisateurLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                afficherMessage("Connexion réussie : " + SecurityContext.getUtilisateurCourant(), false);
            } catch (RuntimeException ex) {
                utilisateurLabel.setText("Aucun utilisateur connecté");
                utilisateurLabel.setStyle("-fx-text-fill: red;");
                afficherMessage(ex.getMessage(), true);
            }
        });
        Button deconnecterButton = new Button("Se déconnecter");
        deconnecterButton.setOnAction(e -> {
            SecurityContext.deconnecter();
            utilisateurLabel.setText("Aucun utilisateur connecté");
            utilisateurLabel.setStyle("-fx-text-fill: red;");
            afficherMessage("Utilisateur déconnecté", false);
        });
        HBox barre = new HBox(8, new Label("Utilisateur :"), usernameField, new Label("Mot de passe :"),
                passwordField, connecterButton, deconnecterButton, utilisateurLabel);
        barre.setPadding(new Insets(0, 0, 12, 0));
        barre.setStyle("-fx-alignment: center-left;");
        return barre;
    }

    // ===== Formulaires : expédition et tronçon =====
    private VBox creerFormulaires() {
        GridPane expeditionGrid = new GridPane();
        expeditionGrid.setHgap(8);
        expeditionGrid.setVgap(8);
        expeditionGrid.addRow(0, new Label("Référence colis :"), referenceColisField);
        expeditionGrid.addRow(1, new Label("Poids (kg) :"), poidsField);
        Button nouvelleButton = new Button("Nouvelle expédition");
        nouvelleButton.setOnAction(e -> nouvelleExpedition());
        expeditionGrid.add(nouvelleButton, 1, 2);

        departCombo.setValue(sites.get(0));
        arriveeCombo.setValue(sites.get(1));
        politiqueCombo.setValue("Standard");
        GridPane tronconGrid = new GridPane();
        tronconGrid.setHgap(8);
        tronconGrid.setVgap(8);
        tronconGrid.addRow(0, new Label("Départ :"), departCombo);
        tronconGrid.addRow(1, new Label("Arrivée :"), arriveeCombo);
        tronconGrid.addRow(2, new Label("Distance (km) :"), distanceField);
        tronconGrid.addRow(3, new Label("Politique :"), politiqueCombo);
        tronconGrid.add(suiviCheck, 1, 4);
        tronconGrid.add(manutentionCheck, 1, 5);
        Button ajouterButton = new Button("Ajouter le tronçon");
        ajouterButton.setOnAction(e -> ajouterTroncon());
        Button supprimerButton = new Button("Supprimer le dernier");
        supprimerButton.setOnAction(e -> executer("Dernier tronçon supprimé", () -> expedition.supprimerDernierTroncon()));
        tronconGrid.add(new HBox(8, ajouterButton, supprimerButton), 1, 6);

        VBox formulaires = new VBox(10, titre("1. Expédition"), expeditionGrid, titre("2. Ajouter un tronçon"), tronconGrid);
        formulaires.setPrefWidth(420);
        formulaires.setPadding(new Insets(0, 12, 0, 0));
        return formulaires;
    }

    // ===== Itinéraire, état, coût et actions =====
    private VBox creerZoneItineraire() {
        Button estimerButton = new Button("Estimer le coût");
        estimerButton.setOnAction(e -> {
            try {
                double cout = expedition.estimerCout();
                afficherMessage(String.format("Coût estimé : %.2f DH", cout), false);
            } catch (RuntimeException ex) {
                afficherMessage(ex.getMessage(), true);
            }
            rafraichir();
        });
        Button expedierButton = new Button("Expédier");
        expedierButton.setOnAction(e -> executer("Colis expédié", () -> expedition.expedier()));
        Button livrerButton = new Button("Confirmer la livraison");
        livrerButton.setOnAction(e -> executer("Livraison confirmée", () -> expedition.confirmerLivraison()));

        itineraireList.setPrefHeight(260);
        expeditionLabel.setStyle("-fx-font-weight: bold;");
        etatLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        coutLabel.setStyle("-fx-font-size: 15px;");
        VBox zone = new VBox(10, titre("3. Itinéraire et cycle de vie"), expeditionLabel, itineraireList,
                etatLabel, coutLabel, new HBox(8, estimerButton, expedierButton, livrerButton));
        zone.setPadding(new Insets(0, 12, 0, 0));
        return zone;
    }

    // ===== Notifications reçues par les abonnés (Observer) =====
    private VBox creerZoneNotifications() {
        notificationsArea.setEditable(false);
        notificationsArea.setWrapText(true);
        notificationsArea.setPrefWidth(330);
        notificationsArea.setPrefHeight(470);
        return new VBox(10, titre("4. Notifications (Observer)"), notificationsArea);
    }

    private void nouvelleExpedition() {
        try {
            Colis colis = new Colis(referenceColisField.getText().trim(), Double.parseDouble(poidsField.getText().trim()));
            compteurExpeditions++;
            expedition = new Expedition(String.format("EXP-%03d", compteurExpeditions), colis);
            expedition.abonner(tableauDeBord);
            expedition.abonner(serviceClient);
            // Abonné graphique : affiche chaque changement d'état dans la zone de notifications
            expedition.abonner((exp, ancienEtat, nouvelEtat) -> notificationsArea.appendText(
                    exp.getReference() + " : " + ancienEtat + " -> " + nouvelEtat
                            + " | statistiques : " + tableauDeBord.getCompteurs() + "\n"));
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
            executer("Tronçon ajouté", () -> expedition.ajouterTroncon(tronconFinal));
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

    // Exécute une opération du modèle : en cas de refus (état ou sécurité), affiche le message, l'état reste inchangé
    private void executer(String succes, Runnable operation) {
        try {
            operation.run();
            afficherMessage(succes, false);
        } catch (RuntimeException ex) {
            afficherMessage("Refusé : " + ex.getMessage(), true);
        }
        rafraichir();
    }

    private void rafraichir() {
        if (expedition == null) {
            return;
        }
        expeditionLabel.setText(expedition.getReference() + " - " + expedition.getColis());
        itineraireList.getItems().clear();
        int numero = 1;
        for (Troncon troncon : expedition.getItineraire()) {
            itineraireList.getItems().add(String.format("%d. %s => %.2f DH", numero++, troncon.getDescription(),
                    troncon.cout(expedition.getColis().getPoidsKg())));
        }
        String etat = expedition.getEtat().getNom();
        etatLabel.setText("État : " + etat);
        String couleur = switch (etat) {
            case "En transit" -> "darkorange";
            case "Livrée" -> "green";
            default -> "steelblue";
        };
        etatLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + couleur + ";");
        if (expedition.isItineraireValide()) {
            coutLabel.setText(String.format("Coût estimé : %.2f DH", expedition.estimerCout()));
        } else {
            coutLabel.setText("Coût estimé : itinéraire non valide");
        }
    }

    private void afficherMessage(String message, boolean erreur) {
        messageLabel.setText(message);
        messageLabel.setStyle(erreur ? "-fx-text-fill: red; -fx-font-weight: bold;" : "-fx-text-fill: green; -fx-font-weight: bold;");
    }

    private Label titre(String texte) {
        Label label = new Label(texte);
        label.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3864;");
        return label;
    }

    public static void main(String[] args) {
        launch(args);
    }
}