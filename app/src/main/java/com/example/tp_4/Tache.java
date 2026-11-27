package com.example.tp_4;

public class Tache {
    private int id;
    private int userId;
    private int matiereId;
    private String titre;
    private String description;
    private String dateEcheance;
    private int statut; // 0 = En cours, 1 = Terminé
    private String priorite; // Haute, Moyenne, Basse

    public Tache(int id, int userId, int matiereId, String titre, String description, String dateEcheance, int statut, String priorite) {
        this.id = id;
        this.userId = userId;
        this.matiereId = matiereId;
        this.titre = titre;
        this.description = description;
        this.dateEcheance = dateEcheance;
        this.statut = statut;
        this.priorite = priorite;
    }

    public Tache(int userId, int matiereId, String titre, String description, String dateEcheance, int statut, String priorite) {
        this(-1, userId, matiereId, titre, description, dateEcheance, statut, priorite);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getMatiereId() {
        return matiereId;
    }

    public void setMatiereId(int matiereId) {
        this.matiereId = matiereId;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDateEcheance() {
        return dateEcheance;
    }

    public void setDateEcheance(String dateEcheance) {
        this.dateEcheance = dateEcheance;
    }

    public int getStatut() {
        return statut;
    }

    public void setStatut(int statut) {
        this.statut = statut;
    }

    public String getPriorite() {
        return priorite;
    }

    public void setPriorite(String priorite) {
        this.priorite = priorite;
    }
}