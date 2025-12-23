package ma.gestionformation.gestionacademique.model;

public class Filiere {
    int id;
    String code;
    String nom;
    String description;

    public Filiere(int id, String code, String nom,  String description) {
        this.id = id;
        this.code = code;
        this.nom = nom;
        this.description = description;
    }

    public int getId() {return id;}

    public String getCode() {return code;}

    public void setCode(String code) {this.code = code;}

    public String getNom() {return nom;}

    public void setNom(String nom) {this.nom = nom;}

    public String getDescription() {return description;}

    public void setDescription(String discription) {this.description = discription;}

    public void setId(int id) {
        this.id = id;
    }
}
