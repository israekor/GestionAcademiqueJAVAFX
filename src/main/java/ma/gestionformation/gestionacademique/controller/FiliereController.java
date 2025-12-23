package ma.gestionformation.gestionacademique.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ma.gestionformation.gestionacademique.dao.CoursDAO;
import ma.gestionformation.gestionacademique.dao.FiliereDAO;
import ma.gestionformation.gestionacademique.model.Cours;
import ma.gestionformation.gestionacademique.model.Filiere;

import java.sql.SQLException;
import java.util.List;

public class FiliereController {

    // ----- TableView des filières -----
    @FXML private TableView<Filiere> tableFilieres;
    @FXML private TableColumn<Filiere, Number> colId;
    @FXML private TableColumn<Filiere, String> colCode;
    @FXML private TableColumn<Filiere, String> colNom;
    @FXML private TableColumn<Filiere, String> colDescription;
    @FXML private TableColumn<Filiere, Number> colNbEleves;

    // ----- Formulaire de saisie -----
    @FXML private TextField tfCode;
    @FXML private TextField tfNom;
    @FXML private TextArea taDescription;

    // ----- Gestion des cours associés -----
    @FXML private ComboBox<Cours> comboCoursDisponibles;
    @FXML private ListView<Cours> listViewCoursActuels;
    @FXML private Button btnAjouterCours;
    @FXML private Button btnRetirerCours;

    private final FiliereDAO filiereDAO = new FiliereDAO();
    private final CoursDAO coursDAO = new CoursDAO();

    private ObservableList<Filiere> filieres = FXCollections.observableArrayList();
    private ObservableList<Cours> tousLesCours = FXCollections.observableArrayList();
    private Filiere filiereCourante = null;

    @FXML
    private void initialize() {
        configurerColonnes();
        tableFilieres.setItems(filieres);

        // Listener sur la sélection dans la table
        tableFilieres.getSelectionModel().selectedItemProperty().addListener((obs, old, newFiliere) -> {
            filiereCourante = newFiliere;
            chargerCoursActuels();
            remplirChampsFiliere();
            mettreAJourEtatBoutons();
        });

        // Listeners pour activer/désactiver les boutons d'association cours
        comboCoursDisponibles.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> mettreAJourEtatBoutons());
        listViewCoursActuels.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> mettreAJourEtatBoutons());

        // Chargement initial
        chargerDonneesInitiales();
    }

    private void configurerColonnes() {
        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCode()));
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colDescription.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription()));
        colNbEleves.setCellValueFactory(c -> {
            try {
                return new SimpleIntegerProperty(filiereDAO.countEleves(c.getValue().getId()));
            } catch (SQLException e) {
                System.err.println("Erreur count élèves pour filière " + c.getValue().getId());
                return new SimpleIntegerProperty(-1);
            }
        });
    }

    private void chargerDonneesInitiales() {
        try {
            filieres.setAll(filiereDAO.findAll());
            tousLesCours.setAll(coursDAO.getAll());
            comboCoursDisponibles.setItems(tousLesCours);
        } catch (SQLException e) {
            alerterErreur("Erreur de chargement initial", e.getMessage());
        }
    }

    private void chargerCoursActuels() {
        if (filiereCourante == null) {
            listViewCoursActuels.getItems().clear();
            return;
        }
        try {
            List<Cours> cours = filiereDAO.getCoursForFiliere(filiereCourante.getId());
            listViewCoursActuels.setItems(FXCollections.observableArrayList(cours));
        } catch (SQLException e) {
            alerterErreur("Erreur chargement des cours associés", e.getMessage());
        }
    }

    private void remplirChampsFiliere() {
        if (filiereCourante == null) {
            viderFormulaire();
            return;
        }
        tfCode.setText(filiereCourante.getCode());
        tfNom.setText(filiereCourante.getNom());
        taDescription.setText(filiereCourante.getDescription());
    }

    @FXML
    private void ajouterFiliere() {
        if (!validerChampsFiliere()) return;

        String code = tfCode.getText().trim();
        String nom = tfNom.getText().trim();
        String description = taDescription.getText().trim();

        try {
            Filiere nouvelle = new Filiere(0, code, nom, description);
            filiereDAO.create(nouvelle);
            chargerDonneesInitiales();
            viderFormulaire();
            tableFilieres.getSelectionModel().clearSelection();
        } catch (SQLException e) {
            alerterErreur("Erreur lors de l'ajout de la filière", e.getMessage());
        }
    }

    @FXML
    private void modifierFiliere() {
        if (filiereCourante == null) {
            alerterErreur("Aucune filière sélectionnée", "Veuillez sélectionner une filière à modifier");
            return;
        }

        if (!validerChampsFiliere()) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Voulez-vous vraiment modifier cette filière ?",
                ButtonType.YES, ButtonType.NO);

        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            filiereCourante.setCode(tfCode.getText().trim());
            filiereCourante.setNom(tfNom.getText().trim());
            filiereCourante.setDescription(taDescription.getText().trim());

            filiereDAO.update(filiereCourante);
            tableFilieres.refresh(); // Rafraîchit l'affichage
            chargerDonneesInitiales(); // Recharge tout pour cohérence (colonne nb élèves)
        } catch (SQLException e) {
            alerterErreur("Erreur lors de la modification", e.getMessage());
        }
    }

    @FXML
    private void supprimerFiliere() {
        if (filiereCourante == null) return;

        try {
            int nbEleves = filiereDAO.countEleves(filiereCourante.getId());
            if (nbEleves > 0) {
                alerterErreur("Suppression impossible",
                        "Cette filière contient " + nbEleves + " élève(s). Veuillez d'abord les réaffecter.");
                return;
            }
        } catch (SQLException e) {
            alerterErreur("Erreur vérification élèves", e.getMessage());
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer la filière \"" + filiereCourante.getNom() + "\" ?",
                ButtonType.YES, ButtonType.NO);

        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                filiereDAO.delete(filiereCourante.getId());
                chargerDonneesInitiales();
                viderFormulaire();
                tableFilieres.getSelectionModel().clearSelection();
            } catch (SQLException e) {
                alerterErreur("Erreur lors de la suppression", e.getMessage());
            }
        }
    }

    // ---------------------------------------
    //      GESTION ASSOCIATION COURS ↔ FILIÈRE
    // ---------------------------------------

    @FXML
    private void ajouterCours() {
        if (filiereCourante == null || comboCoursDisponibles.getValue() == null) return;

        Cours cours = comboCoursDisponibles.getValue();

        try {
            filiereDAO.associateCours(filiereCourante.getId(), cours.getId());
            chargerCoursActuels();
        } catch (SQLException e) {
            // Gestion cas doublon (code 23000 = violation contrainte unique)
            if ("23000".equals(e.getSQLState())) {
                alerterErreur("Cours déjà associé", "Ce cours est déjà dans la filière.");
            } else {
                alerterErreur("Erreur association cours", e.getMessage());
            }
        }
    }

    @FXML
    private void retirerCours() {
        Cours selected = listViewCoursActuels.getSelectionModel().getSelectedItem();
        if (selected == null || filiereCourante == null) return;

        try {
            filiereDAO.dissociateCours(filiereCourante.getId(), selected.getId());
            chargerCoursActuels();
        } catch (SQLException e) {
            alerterErreur("Erreur lors du retrait du cours", e.getMessage());
        }
    }

    // ---------------------------------------
    //      MÉTHODES UTILITAIRES
    // ---------------------------------------

    private boolean validerChampsFiliere() {
        String code = tfCode.getText().trim();
        String nom = tfNom.getText().trim();

        if (code.isEmpty() || nom.isEmpty()) {
            alerterErreur("Champs obligatoires", "Le code et le nom sont obligatoires.");
            return false;
        }

        if (code.length() < 2) {
            alerterErreur("Code trop court", "Le code doit contenir au moins 2 caractères.");
            return false;
        }

        return true;
    }

    private void mettreAJourEtatBoutons() {
        boolean hasFiliere = filiereCourante != null;
        btnAjouterCours.setDisable(!hasFiliere || comboCoursDisponibles.getValue() == null);
        btnRetirerCours.setDisable(!hasFiliere || listViewCoursActuels.getSelectionModel().isEmpty());
    }

    private void viderFormulaire() {
        tfCode.clear();
        tfNom.clear();
        taDescription.clear();
        filiereCourante = null;
        listViewCoursActuels.getItems().clear();
        comboCoursDisponibles.getSelectionModel().clearSelection();
    }

    private void alerterErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}