package ma.gestionformation.gestionacademique.model;

public class Cours {
    int id;
    String code;
    String intitule;

    public Cours(int id, String code, String intitule) {
        this.id = id;
        this.code = code;
        this.intitule = intitule;
    }
    public int getId() {return id;}
    public String getCode() {return code;}
    public void setCode(String code) {this.code = code;}
    public String getIntitule() {return intitule;}
    public void setIntitule(String intitule) {this.intitule = intitule;}

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return code + " - " + intitule;
    }
}
