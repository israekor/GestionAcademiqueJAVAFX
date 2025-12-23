module ma.gestionformation.gestionacademique {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    // Ouverture uniquement des packages contenant des contrôleurs FXML
    opens ma.gestionformation.gestionacademique.controller to javafx.fxml;

    // Exportation du point d'entrée principal
    exports ma.gestionformation.gestionacademique;
}