package ma.gestionformation.gestionacademique.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainController {

    public void openFiliereView() {
        loadView("/ma/gestionformation/gestionacademique/view/filiere.fxml", "Gestion des Filières");
    }

    public void openEleveView() {
        loadView("/ma/gestionformation/gestionacademique/view/eleve.fxml", "Gestion des Élèves");
    }

    public void openCoursView() {
        loadView("/ma/gestionformation/gestionacademique/view/cours.fxml", "Gestion des Cours");
    }

    private void loadView(String fxmlPath, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace(); // IMPORTANT pour debug
        }
    }
}
