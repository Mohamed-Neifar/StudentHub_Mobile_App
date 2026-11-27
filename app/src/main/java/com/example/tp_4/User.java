package com.example.tp_4;

public class User {
    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String password;
    private boolean isEmailVerified;

    public User(int id, String nom, String prenom, String email, String password, boolean isEmailVerified) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.password = password;
        this.isEmailVerified = isEmailVerified;
    }

    public User(String nom, String prenom, String email, String password, boolean isEmailVerified) {
        this(-1, nom, prenom, email, password, isEmailVerified);
    }

    public User(String nom, String prenom, String email, String password) {
        this(-1, nom, prenom, email, password, false);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isEmailVerified() {
        return isEmailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        isEmailVerified = emailVerified;
    }
}