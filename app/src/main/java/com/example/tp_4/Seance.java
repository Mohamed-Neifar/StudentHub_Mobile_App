package com.example.tp_4;

public class Seance {
    private int id;
    private int userId;
    private int matiereId;
    private String jour; // Lundi, Mardi, Mercredi, Jeudi, Vendredi, Samedi
    private String heureDebut; // ex: "08:30"
    private String heureFin; // ex: "10:30"
    private String salle; // ex: "Salle C12"

    public Seance(int id, int userId, int matiereId, String jour, String heureDebut, String heureFin, String salle) {
        this.id = id;
        this.userId = userId;
        this.matiereId = matiereId;
        this.jour = jour;
        this.heureDebut = heureDebut;
        this.heureFin = heureFin;
        this.salle = salle;
    }

    public Seance(int userId, int matiereId, String jour, String heureDebut, String heureFin, String salle) {
        this(-1, userId, matiereId, jour, heureDebut, heureFin, salle);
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

    public String getJour() {
        return jour;
    }

    public void setJour(String jour) {
        this.jour = jour;
    }

    public String getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(String heureDebut) {
        this.heureDebut = heureDebut;
    }

    public String getHeureFin() {
        return heureFin;
    }

    public void setHeureFin(String heureFin) {
        this.heureFin = heureFin;
    }

    public String getSalle() {
        return salle;
    }

    public void setSalle(String salle) {
        this.salle = salle;
    }
}