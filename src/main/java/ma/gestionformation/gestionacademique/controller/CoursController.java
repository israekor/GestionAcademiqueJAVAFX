package ma.gestionformation.gestionacademique.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import ma.gestionformation.gestionacademique.dao.CoursDAO;
import ma.gestionformation.gestionacademique.model.Cours;

import java.sql.SQLException;

public class CoursController {

    @FXML private TableView<Cours> tableCours;
    @FXML private TableColumn<Cours, Number> colId;
    @FXML private TableColumn<Cours, String> colCode;
    @FXML private TableColumn<Cours, String> colIntitule;

    @FXML private TextField tfCode;
    @FXML private TextField tfIntitule;

    private final CoursDAO coursDAO = new CoursDAO();
    private ObservableList<Cours> coursList = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colCode.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getCode()));
        colIntitule.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getIntitule()));

        tableCours.setItems(coursList);
        chargerLesCours();

        // Remplir les champs quand on sélectionne une ligne
        tableCours.getSelectionModel().selectedItemProperty().addListener((obs, old, newCours) -> {
            if (newCours != null) {
                tfCode.setText(newCours.getCode());
                tfIntitule.setText(newCours.getIntitule());
            }
        });
    }

    private void chargerLesCours() {
        try {
            coursList.setAll(coursDAO.getAll());
        } catch (SQLException e) {
            montrerErreur("Impossible de charger les cours", e);
        }
    }

    @FXML
    private void btnAjouter() {
        String code = tfCode.getText().trim();
        String intitule = tfIntitule.getText().trim();

        if (code.isEmpty() || intitule.isEmpty()) {
            montrerErreur("Champs obligatoires", "Code et intitulé sont obligatoires");
            return;
        }

        try {
            Cours nouveauCours = new Cours(0, code, intitule);
            coursDAO.create(nouveauCours);
            chargerLesCours();
            viderChamps();
        } catch (SQLException e) {
            montrerErreur("Erreur lors de l'ajout", e);
        }
    }

    @FXML
    private void btnModifier() {
        Cours selection = tableCours.getSelectionModel().getSelectedItem();
        if (selection == null) {
            montrerErreur("Aucune sélection", "Veuillez sélectionner un cours à modifier");
            return;
        }

        String code = tfCode.getText().trim();
        String intitule = tfIntitule.getText().trim();

        if (code.isEmpty() || intitule.isEmpty()) {
            montrerErreur("Champs obligatoires", "Code et intitulé sont obligatoires");
            return;
        }

        try {
            selection.setCode(code);
            selection.setIntitule(intitule);
            coursDAO.update(selection);
            tableCours.refresh();
            viderChamps();
        } catch (SQLException e) {
            montrerErreur("Erreur modification", e);
        }
    }

    @FXML
    private void btnSupprimer() {
        Cours selection = tableCours.getSelectionModel().getSelectedItem();
        if (selection == null) {
            montrerErreur("Aucune sélection", "Sélectionnez un cours à supprimer");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation");
        confirmation.setHeaderText("Supprimer le cours ?");
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer : " + selection.getIntitule());

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                coursDAO.delete(selection.getId());
                chargerLesCours();
                viderChamps();
            } catch (SQLException e) {
                montrerErreur("Erreur suppression", e);
            }
        }
    }

    private void viderChamps() {
        tfCode.clear();
        tfIntitule.clear();
    }

    private void montrerErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void montrerErreur(String titre, Exception ex) {
        montrerErreur(titre, ex.getMessage());
    }
}