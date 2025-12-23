package ma.gestionformation.gestionacademique;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        // Chargement correct du fichier FXML
        Parent root = FXMLLoader.load(getClass().getResource("/ma/gestionformation/gestionacademique/view/main.fxml"));

        primaryStage.setTitle("Gestion Académique Avancée");
        primaryStage.setScene(new Scene(root));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}