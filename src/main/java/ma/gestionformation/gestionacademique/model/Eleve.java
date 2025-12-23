package ma.gestionformation.gestionacademique.model;

public class Eleve {
    int id;
    String matricule;
    String nom;
    String prenom;
    String email;
    String statut;
    int filiere_id;

    public Eleve(int id, String matricule, String nom, String prenom, String email, String statut, int filiere_id) {
        this.id = id;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.statut = statut;
        this.filiere_id = filiere_id;
    }

    public int getId() {
        return id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getFiliereId() {
        return filiere_id;
    }

    public void setFiliereId(int filiere_id) {
        this.filiere_id = filiere_id;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setFiliere_id(int filiere_id) {
        this.filiere_id = filiere_id;
    }
}
