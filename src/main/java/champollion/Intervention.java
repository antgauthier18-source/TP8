package champollion;

import java.time.LocalDate;

public class Intervention {
    private final Enseignant intervenant;
    private final UE matiere;
    private final Salle lieu;
    private final TypeIntervention type;
    private final LocalDate debut;
    private final int heureDebut;
    private final int duree;
    private boolean annulee = false;

    public Intervention(Enseignant intervenant, UE matiere, Salle lieu, TypeIntervention type,
            LocalDate debut, int heureDebut, int duree) {
        this.intervenant = intervenant;
        this.matiere = matiere;
        this.lieu = lieu;
        this.type = type;
        this.debut = debut;
        this.heureDebut = heureDebut;
        this.duree = duree;
    }

    public Enseignant getIntervenant() {
        return intervenant;
    }

    public UE getMatiere() {
        return matiere;
    }

    public Salle getLieu() {
        return lieu;
    }

    public TypeIntervention getType() {
        return type;
    }

    public LocalDate getDebut() {
        return debut;
    }

    public int getDuree() {
        return duree;
    }

    public boolean isAnnulee() {
        return annulee;
    }

    public void setAnnulee(boolean annulee) {
        this.annulee = annulee;
    }
}
