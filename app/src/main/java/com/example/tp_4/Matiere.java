package com.example.tp_4;

public class Matiere {
    private int id;
    private int userId;
    private String nom;
    private String code;
    private String professeur;
    private String couleur;

    public Matiere(int id, int userId, String nom, String code, String professeur, String couleur) {
        this.id = id;
        this.userId = userId;
        this.nom = nom;
        this.code = code;
        this.professeur = professeur;
        this.couleur = couleur;
    }

    public Matiere(int userId, String nom, String code, String professeur, String couleur) {
        this(-1, userId, nom, code, professeur, couleur);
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

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getProfesseur() {
        return professeur;
    }

    public void setProfesseur(String professeur) {
        this.professeur = professeur;
    }

    public String getCouleur() {
        return couleur;
    }

    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }
}