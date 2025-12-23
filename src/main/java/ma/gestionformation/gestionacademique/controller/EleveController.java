package ma.gestionformation.gestionacademique.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ma.gestionformation.gestionacademique.dao.CoursDAO;
import ma.gestionformation.gestionacademique.dao.DossierDAO;
import ma.gestionformation.gestionacademique.dao.EleveDAO;
import ma.gestionformation.gestionacademique.dao.FiliereDAO;
import ma.gestionformation.gestionacademique.model.Cours;
import ma.gestionformation.gestionacademique.model.DossierAdministratif;
import ma.gestionformation.gestionacademique.model.Eleve;
import ma.gestionformation.gestionacademique.model.Filiere;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class EleveController {

    // ─── Table & colonnes ───────────────────────────────────────
    @FXML private TableView<Eleve> tableEleves;
    @FXML private TableColumn<Eleve, String> colMatricule, colNom, colPrenom, colEmail, colStatut;
    @FXML private TableColumn<Eleve, String> colFiliere;

    // ─── Champs élève ───────────────────────────────────────────
    @FXML private TextField tfMatricule, tfNom, tfPrenom, tfEmail;
    @FXML private ComboBox<Filiere> cbFiliere;
    @FXML private ComboBox<String> cbStatut;

    // ─── Inscriptions aux cours ────────────────────────────────
    @FXML private ComboBox<Cours> comboCoursDisponibles;
    @FXML private ListView<Cours> listViewCoursInscrits;
    @FXML private Button btnInscrireCours;
    @FXML private Button btnDesinscrireCours;

    // ─── Dossier administratif ─────────────────────────────────
    @FXML private TextField tfNumeroInscription;
    @FXML private DatePicker dpDateCreation;
    @FXML private Label lblStatutDossier;
    @FXML private Button btnCreerDossier;
    @FXML private Button btnModifierDossier;
    @FXML private Button btnSupprimerDossier;

    // ─── DAOs ──────────────────────────────────────────────────
    private final EleveDAO eleveDAO = new EleveDAO();
    private final FiliereDAO filiereDAO = new FiliereDAO();
    private final CoursDAO coursDAO = new CoursDAO();
    private final DossierDAO dossierDAO = new DossierDAO();

    // ─── Collections ───────────────────────────────────────────
    private ObservableList<Eleve> eleves = FXCollections.observableArrayList();
    private ObservableList<Filiere> filieres = FXCollections.observableArrayList();
    private ObservableList<Cours> coursDisponibles = FXCollections.observableArrayList();

    // ─── État courant ──────────────────────────────────────────
    private Eleve eleveSelectionne = null;
    private DossierAdministratif dossierCourant = null;

    @FXML
    private void initialize() {
        configurerColonnesTableau();
        chargerDonneesInitiales();

        // Listener sélection élève
        tableEleves.getSelectionModel().selectedItemProperty().addListener((obs, old, newEleve) -> {
            if (newEleve != null) {
                eleveSelectionne = newEleve;
                remplirChampsEleve(newEleve);
                chargerDossierEleve(newEleve.getId());
                chargerCoursInscrits(newEleve.getId());
                chargerCoursDisponibles(newEleve.getFiliereId());
            }
        });

        listViewCoursInscrits.setCellFactory(lv -> new ListCell<Cours>() {
            @Override
            protected void updateItem(Cours item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());  // Utilise explicitement toString()
                }
            }
        });

        // Sélectionne le premier élève pour tester tout de suite
        if (!eleves.isEmpty()) {
            tableEleves.getSelectionModel().select(0);
        }
    }

    private void configurerColonnesTableau() {
        colMatricule.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMatricule()));
        colNom.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNom()));
        colPrenom.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPrenom()));
        colEmail.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
        colStatut.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatut()));
        colFiliere.setCellValueFactory(cell -> {
            try {
                Filiere f = filiereDAO.findById(cell.getValue().getFiliereId());
                return new SimpleStringProperty(f != null ? f.getNom() : "Inconnu");
            } catch (SQLException e) {
                return new SimpleStringProperty("Erreur");
            }
        });
    }

    private void chargerDonneesInitiales() {
        try {
            filieres.setAll(filiereDAO.findAll());
            cbFiliere.setItems(filieres);
            cbStatut.getItems().addAll("ACTIF", "INACTIF", "SUSPENDU");
            eleves.setAll(eleveDAO.getAll());
            tableEleves.setItems(eleves);
        } catch (SQLException e) {
            montrerErreur("Erreur chargement initial", e);
        }
    }

    @FXML
    private void ajouterEleve() {
        if (!champsEleveValides()) return;
        try {
            Eleve nouveau = new Eleve(0, tfMatricule.getText().trim(), tfNom.getText().trim(), tfPrenom.getText().trim(), tfEmail.getText().trim(), cbStatut.getValue(), cbFiliere.getValue().getId());
            eleveDAO.create(nouveau);
            rafraichirListeEleves();
            viderTousLesChamps();
        } catch (SQLException e) {
            montrerErreur("Erreur ajout élève", e);
        }
    }

    @FXML
    private void modifierEleve() {
        if (eleveSelectionne == null) {
            montrerErreur("Aucune sélection", "Sélectionnez un élève à modifier");
            return;
        }
        if (!champsEleveValides()) return;
        try {
            eleveSelectionne.setMatricule(tfMatricule.getText().trim());
            eleveSelectionne.setNom(tfNom.getText().trim());
            eleveSelectionne.setPrenom(tfPrenom.getText().trim());
            eleveSelectionne.setEmail(tfEmail.getText().trim());
            eleveSelectionne.setStatut(cbStatut.getValue());
            eleveSelectionne.setFiliereId(cbFiliere.getValue().getId());
            eleveDAO.update(eleveSelectionne);
            tableEleves.refresh();
        } catch (SQLException e) {
            montrerErreur("Erreur modification", e);
        }
    }

    @FXML
    private void supprimerEleve() {
        if (eleveSelectionne == null) {
            montrerErreur("Aucune sélection", "Sélectionnez un élève à supprimer");
            return;
        }
        if (!confirmerSuppression("l'élève " + eleveSelectionne.getNom())) return;
        try {
            eleveDAO.delete(eleveSelectionne.getId());
            rafraichirListeEleves();
            viderTousLesChamps();
        } catch (SQLException e) {
            montrerErreur("Erreur suppression", e);
        }
    }

    private void chargerDossierEleve(int eleveId) {
        try {
            dossierCourant = dossierDAO.findByEleveId(eleveId);
            if (dossierCourant != null) {
                tfNumeroInscription.setText(dossierCourant.getNumero_inscription());
                dpDateCreation.setValue(dossierCourant.getCreation_date());
                lblStatutDossier.setText("Dossier existant");
            } else {
                viderChampsDossier();
                lblStatutDossier.setText("Aucun dossier");
            }
        } catch (SQLException e) {
            montrerErreur("Erreur chargement dossier", e);
        }
    }

    private void chargerCoursInscrits(int eleveId) {
        try {
            List<Cours> inscrits = eleveDAO.getCoursInscrits(eleveId);
            ObservableList<Cours> observableInscrits = FXCollections.observableArrayList(inscrits);

            listViewCoursInscrits.setItems(observableInscrits);
            listViewCoursInscrits.refresh();  // ← Force le redraw immédiat

            System.out.println("Cours inscrits chargés : " + observableInscrits.size() + " items");
        } catch (SQLException e) {
            montrerErreur("Erreur chargement cours inscrits", e);
        }
    }

    private void chargerCoursDisponibles(int filiereId) {
        try {
            List<Cours> coursFiliere = filiereDAO.getCoursForFiliere(filiereId);
            comboCoursDisponibles.setItems(FXCollections.observableArrayList(coursFiliere));
        } catch (SQLException e) {
            montrerErreur("Erreur chargement cours disponibles", e);
        }
    }

    @FXML
    private void inscrireCours() {
        if (eleveSelectionne == null || comboCoursDisponibles.getValue() == null) return;
        try {
            eleveDAO.enrollInCours(eleveSelectionne.getId(), comboCoursDisponibles.getValue().getId());
            chargerCoursInscrits(eleveSelectionne.getId());
        } catch (SQLException e) {
            montrerErreur("Erreur inscription cours", e);
        }
    }

    @FXML
    private void desinscrireCours() {
        Cours coursSel = listViewCoursInscrits.getSelectionModel().getSelectedItem();
        if (coursSel == null || eleveSelectionne == null) return;
        try {
            eleveDAO.unenrollFromCours(eleveSelectionne.getId(), coursSel.getId());
            chargerCoursInscrits(eleveSelectionne.getId());
        } catch (SQLException e) {
            montrerErreur("Erreur désinscription", e);
        }
    }

    @FXML
    private void creerDossier() {
        if (eleveSelectionne == null) {
            montrerErreur("Aucun élève", "Sélectionnez un élève");
            return;
        }
        if (dossierCourant != null) {
            montrerErreur("Dossier existant", "Cet élève a déjà un dossier");
            return;
        }
        if (!champsDossierValides()) return;
        try {
            DossierAdministratif nouveau = new DossierAdministratif(0, tfNumeroInscription.getText().trim(), dpDateCreation.getValue(), eleveSelectionne.getId());
            dossierDAO.create(nouveau);
            chargerDossierEleve(eleveSelectionne.getId());
            montrerInfo("Succès", "Dossier créé");
        } catch (SQLException e) {
            montrerErreur("Erreur création dossier", e);
        }
    }

    @FXML
    private void modifierDossier() {
        if (dossierCourant == null) {
            montrerErreur("Aucun dossier", "Pas de dossier à modifier");
            return;
        }
        if (!champsDossierValides()) return;
        try {
            dossierCourant.setNumero_inscription(tfNumeroInscription.getText().trim());
            dossierCourant.setCreation_date(dpDateCreation.getValue());
            dossierDAO.update(dossierCourant);
            montrerInfo("Succès", "Dossier modifié");
        } catch (SQLException e) {
            montrerErreur("Erreur modification dossier", e);
        }
    }

    @FXML
    private void supprimerDossier() {
        if (dossierCourant == null) {
            montrerErreur("Aucun dossier", "Pas de dossier à supprimer");
            return;
        }
        if (!confirmerSuppression("le dossier")) return;
        try {
            dossierDAO.delete(dossierCourant.getId());
            viderChampsDossier();
            lblStatutDossier.setText("Aucun dossier");
            dossierCourant = null;
            montrerInfo("Succès", "Dossier supprimé");
        } catch (SQLException e) {
            montrerErreur("Erreur suppression dossier", e);
        }
    }

    private boolean champsEleveValides() {
        if (tfMatricule.getText().trim().isEmpty() || tfNom.getText().trim().isEmpty() ||
                tfPrenom.getText().trim().isEmpty() || tfEmail.getText().trim().isEmpty() ||
                cbFiliere.getValue() == null || cbStatut.getValue() == null) {
            montrerErreur("Champs incomplets", "Tous les champs de l’élève sont obligatoires");
            return false;
        }
        return true;
    }

    private boolean champsDossierValides() {
        if (tfNumeroInscription.getText().trim().isEmpty() || dpDateCreation.getValue() == null) {
            montrerErreur("Champs dossier incomplets", "Numéro et date sont obligatoires");
            return false;
        }
        return true;
    }

    private void remplirChampsEleve(Eleve e) {
        tfMatricule.setText(e.getMatricule());
        tfNom.setText(e.getNom());
        tfPrenom.setText(e.getPrenom());
        tfEmail.setText(e.getEmail());
        cbStatut.setValue(e.getStatut());
        try {
            Filiere f = filiereDAO.findById(e.getFiliereId());
            cbFiliere.setValue(f);
        } catch (Exception ex) {
            cbFiliere.setValue(null);
        }
    }

    private void viderChampsEleve() {
        tfMatricule.clear();
        tfNom.clear();
        tfPrenom.clear();
        tfEmail.clear();
        cbFiliere.setValue(null);
        cbStatut.setValue(null);
    }

    private void viderChampsDossier() {
        tfNumeroInscription.clear();
        dpDateCreation.setValue(null);
        dossierCourant = null;
    }

    private void viderTousLesChamps() {
        viderChampsEleve();
        viderChampsDossier();
        listViewCoursInscrits.getItems().clear();
        comboCoursDisponibles.getItems().clear();
    }

    private boolean confirmerSuppression(String quoi) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Confirmez-vous la suppression de " + quoi + " ?",
                ButtonType.YES, ButtonType.NO);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void rafraichirListeEleves() {
        try {
            eleves.setAll(eleveDAO.getAll());
            tableEleves.setItems(eleves);
        } catch (SQLException e) {
            montrerErreur("Erreur rechargement liste", e);
        }
    }

    private void montrerErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void montrerErreur(String titre, Exception e) {
        montrerErreur(titre, e.getMessage());
    }

    private void montrerInfo(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}