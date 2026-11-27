package com.example.tp_4;

public class Note {
    private int id;
    private int userId;
    private int matiereId;
    private double valeur;
    private double coefficient;
    private String typeExamen; // DS, Examen, TP

    public Note(int id, int userId, int matiereId, double valeur, double coefficient, String typeExamen) {
        this.id = id;
        this.userId = userId;
        this.matiereId = matiereId;
        this.valeur = valeur;
        this.coefficient = coefficient;
        this.typeExamen = typeExamen;
    }

    public Note(int userId, int matiereId, double valeur, double coefficient, String typeExamen) {
        this(-1, userId, matiereId, valeur, coefficient, typeExamen);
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

    public double getValeur() {
        return valeur;
    }

    public void setValeur(double valeur) {
        this.valeur = valeur;
    }

    public double getCoefficient() {
        return coefficient;
    }

    public void setCoefficient(double coefficient) {
        this.coefficient = coefficient;
    }

    public String getTypeExamen() {
        return typeExamen;
    }

    public void setTypeExamen(String typeExamen) {
        this.typeExamen = typeExamen;
    }
}