package ma.gestionformation.gestionacademique.model;

import java.time.LocalDate;
import java.util.Date;

public class DossierAdministratif {
    int id;
    String numero_inscription;
    LocalDate creation_date;
    int eleve_id;

    public DossierAdministratif(int id, String numero_inscription, LocalDate creation_date, int eleve_id) {
        this.id = id;
        this.numero_inscription = numero_inscription;
        this.creation_date = creation_date;
        this.eleve_id = eleve_id;
    }

    public int getId() {
        return id;
    }

    public String getNumero_inscription() {
        return numero_inscription;
    }

    public void setNumero_inscription(String numero_inscription) {
        this.numero_inscription = numero_inscription;
    }

    public LocalDate getCreation_date() {
        return creation_date;
    }

    public void setCreation_date(LocalDate creation_date) {
        this.creation_date = creation_date;
    }

    public int getEleve_id() {
        return eleve_id;
    }

    public void setEleve_id(int eleve_id) {
        this.eleve_id = eleve_id;
    }

    public void setId(int id) {
        this.id = id;
    }

}
