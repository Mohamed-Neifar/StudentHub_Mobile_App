package com.example.tp_4;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    // Nom et version de la base de données
    private static final String DATABASE_NAME = "gestion_comptes.db";
    private static final int DATABASE_VERSION = 4;

    // Table USERS
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NOM = "nom";
    public static final String COLUMN_PRENOM = "prenom";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_IS_EMAIL_VERIFIED = "is_email_verified";

    // Table MATIERES
    public static final String TABLE_MATIERES = "matieres";
    public static final String COLUMN_MATIERE_ID = "id";
    public static final String COLUMN_MATIERE_USER_ID = "user_id";
    public static final String COLUMN_MATIERE_NOM = "nom";
    public static final String COLUMN_MATIERE_CODE = "code";
    public static final String COLUMN_MATIERE_PROFESSEUR = "professeur";
    public static final String COLUMN_MATIERE_COULEUR = "couleur";

    // Table TACHES
    public static final String TABLE_TACHES = "taches";
    public static final String COLUMN_TACHE_ID = "id";
    public static final String COLUMN_TACHE_USER_ID = "user_id";
    public static final String COLUMN_TACHE_MATIERE_ID = "matiere_id";
    public static final String COLUMN_TACHE_TITRE = "titre";
    public static final String COLUMN_TACHE_DESCRIPTION = "description";
    public static final String COLUMN_TACHE_DATE_ECHEANCE = "date_echeance";
    public static final String COLUMN_TACHE_STATUT = "statut";
    public static final String COLUMN_TACHE_PRIORITE = "priorite";

    // Table NOTES
    public static final String TABLE_NOTES = "notes";
    public static final String COLUMN_NOTE_ID = "id";
    public static final String COLUMN_NOTE_USER_ID = "user_id";
    public static final String COLUMN_NOTE_MATIERE_ID = "matiere_id";
    public static final String COLUMN_NOTE_VALEUR = "valeur";
    public static final String COLUMN_NOTE_COEFFICIENT = "coefficient";
    public static final String COLUMN_NOTE_TYPE_EXAMEN = "type_examen";

    // Table SEANCES (Emploi du temps)
    public static final String TABLE_SEANCES = "seances";
    public static final String COLUMN_SEANCE_ID = "id";
    public static final String COLUMN_SEANCE_USER_ID = "user_id";
    public static final String COLUMN_SEANCE_MATIERE_ID = "matiere_id";
    public static final String COLUMN_SEANCE_JOUR = "jour";
    public static final String COLUMN_SEANCE_HEURE_DEBUT = "heure_debut";
    public static final String COLUMN_SEANCE_HEURE_FIN = "heure_fin";
    public static final String COLUMN_SEANCE_SALLE = "salle";

    // Requêtes SQL de création
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_NOM + " TEXT NOT NULL, " +
            COLUMN_PRENOM + " TEXT NOT NULL, " +
            COLUMN_EMAIL + " TEXT NOT NULL UNIQUE, " +
            COLUMN_PASSWORD + " TEXT NOT NULL, " +
            COLUMN_IS_EMAIL_VERIFIED + " INTEGER DEFAULT 0" +
            ");";

    private static final String CREATE_TABLE_MATIERES = "CREATE TABLE " + TABLE_MATIERES + " (" +
            COLUMN_MATIERE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_MATIERE_USER_ID + " INTEGER NOT NULL, " +
            COLUMN_MATIERE_NOM + " TEXT NOT NULL, " +
            COLUMN_MATIERE_CODE + " TEXT, " +
            COLUMN_MATIERE_PROFESSEUR + " TEXT, " +
            COLUMN_MATIERE_COULEUR + " TEXT, " +
            "FOREIGN KEY(" + COLUMN_MATIERE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ") ON DELETE CASCADE" +
            ");";

    private static final String CREATE_TABLE_TACHES = "CREATE TABLE " + TABLE_TACHES + " (" +
            COLUMN_TACHE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_TACHE_USER_ID + " INTEGER NOT NULL, " +
            COLUMN_TACHE_MATIERE_ID + " INTEGER, " +
            COLUMN_TACHE_TITRE + " TEXT NOT NULL, " +
            COLUMN_TACHE_DESCRIPTION + " TEXT, " +
            COLUMN_TACHE_DATE_ECHEANCE + " TEXT, " +
            COLUMN_TACHE_STATUT + " INTEGER DEFAULT 0, " +
            COLUMN_TACHE_PRIORITE + " TEXT, " +
            "FOREIGN KEY(" + COLUMN_TACHE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ") ON DELETE CASCADE, " +
            "FOREIGN KEY(" + COLUMN_TACHE_MATIERE_ID + ") REFERENCES " + TABLE_MATIERES + "(" + COLUMN_MATIERE_ID + ") ON DELETE SET NULL" +
            ");";

    private static final String CREATE_TABLE_NOTES = "CREATE TABLE " + TABLE_NOTES + " (" +
            COLUMN_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_NOTE_USER_ID + " INTEGER NOT NULL, " +
            COLUMN_NOTE_MATIERE_ID + " INTEGER NOT NULL, " +
            COLUMN_NOTE_VALEUR + " REAL NOT NULL, " +
            COLUMN_NOTE_COEFFICIENT + " REAL DEFAULT 1.0, " +
            COLUMN_NOTE_TYPE_EXAMEN + " TEXT, " +
            "FOREIGN KEY(" + COLUMN_NOTE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ") ON DELETE CASCADE, " +
            "FOREIGN KEY(" + COLUMN_NOTE_MATIERE_ID + ") REFERENCES " + TABLE_MATIERES + "(" + COLUMN_MATIERE_ID + ") ON DELETE CASCADE" +
            ");";

    private static final String CREATE_TABLE_SEANCES = "CREATE TABLE " + TABLE_SEANCES + " (" +
            COLUMN_SEANCE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_SEANCE_USER_ID + " INTEGER NOT NULL, " +
            COLUMN_SEANCE_MATIERE_ID + " INTEGER NOT NULL, " +
            COLUMN_SEANCE_JOUR + " TEXT NOT NULL, " +
            COLUMN_SEANCE_HEURE_DEBUT + " TEXT NOT NULL, " +
            COLUMN_SEANCE_HEURE_FIN + " TEXT NOT NULL, " +
            COLUMN_SEANCE_SALLE + " TEXT, " +
            "FOREIGN KEY(" + COLUMN_SEANCE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + ") ON DELETE CASCADE, " +
            "FOREIGN KEY(" + COLUMN_SEANCE_MATIERE_ID + ") REFERENCES " + TABLE_MATIERES + "(" + COLUMN_MATIERE_ID + ") ON DELETE CASCADE" +
            ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_MATIERES);
        db.execSQL(CREATE_TABLE_TACHES);
        db.execSQL(CREATE_TABLE_NOTES);
        db.execSQL(CREATE_TABLE_SEANCES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_IS_EMAIL_VERIFIED + " INTEGER DEFAULT 0;");
        }
        if (oldVersion < 3) {
            db.execSQL(CREATE_TABLE_MATIERES);
            db.execSQL(CREATE_TABLE_TACHES);
            db.execSQL(CREATE_TABLE_NOTES);
        }
        if (oldVersion < 4) {
            db.execSQL(CREATE_TABLE_SEANCES);
        }
    }

    // =========================================================================
    // CRUD USERS
    // =========================================================================

    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_ID},
                COLUMN_EMAIL + "=?",
                new String[]{email},
                null, null, null);

        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) {
            cursor.close();
        }
        return exists;
    }

    public boolean insertUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NOM, user.getNom());
        values.put(COLUMN_PRENOM, user.getPrenom());
        values.put(COLUMN_EMAIL, user.getEmail());
        values.put(COLUMN_PASSWORD, user.getPassword());
        values.put(COLUMN_IS_EMAIL_VERIFIED, user.isEmailVerified() ? 1 : 0);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean updateEmailVerificationStatus(String email, boolean isVerified) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_EMAIL_VERIFIED, isVerified ? 1 : 0);

        int rows = db.update(TABLE_USERS, values, COLUMN_EMAIL + "=?", new String[]{email});
        return rows > 0;
    }

    public boolean isEmailVerified(String email) {
        User user = getUserByEmail(email);
        return user != null && user.isEmailVerified();
    }

    public User getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        User user = null;

        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_ID, COLUMN_NOM, COLUMN_PRENOM, COLUMN_EMAIL, COLUMN_PASSWORD, COLUMN_IS_EMAIL_VERIFIED},
                COLUMN_EMAIL + "=?",
                new String[]{email},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            String nom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOM));
            String prenom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRENOM));
            String userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));
            String password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD));
            int verifiedInt = cursor.getColumnIndex(COLUMN_IS_EMAIL_VERIFIED) != -1 ?
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_EMAIL_VERIFIED)) : 0;

            user = new User(id, nom, prenom, userEmail, password, verifiedInt == 1);
            cursor.close();
        }

        return user;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        User user = null;

        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_ID, COLUMN_NOM, COLUMN_PRENOM, COLUMN_EMAIL, COLUMN_PASSWORD, COLUMN_IS_EMAIL_VERIFIED},
                COLUMN_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            String nom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOM));
            String prenom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRENOM));
            String userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL));
            String password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD));
            int verifiedInt = cursor.getColumnIndex(COLUMN_IS_EMAIL_VERIFIED) != -1 ?
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_EMAIL_VERIFIED)) : 0;

            user = new User(id, nom, prenom, userEmail, password, verifiedInt == 1);
            cursor.close();
        }

        return user;
    }

    public boolean updateUser(int userId, String nom, String prenom, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NOM, nom);
        values.put(COLUMN_PRENOM, prenom);
        if (newPassword != null && !newPassword.trim().isEmpty()) {
            values.put(COLUMN_PASSWORD, newPassword.trim());
        }

        int rows = db.update(TABLE_USERS, values, COLUMN_ID + "=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean deleteUser(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_USERS, COLUMN_ID + "=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public int getUserIdByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        int userId = -1;

        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_ID},
                COLUMN_EMAIL + "=?",
                new String[]{email},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
            cursor.close();
        }

        return userId;
    }

    // =========================================================================
    // COMPTAGE ET DASHBOARD STATS
    // =========================================================================

    public int getSubjectCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        int count = 0;
        Cursor cursor = db.query(TABLE_MATIERES,
                new String[]{"COUNT(*)"},
                COLUMN_MATIERE_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public int getTaskCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        int count = 0;
        Cursor cursor = db.query(TABLE_TACHES,
                new String[]{"COUNT(*)"},
                COLUMN_TACHE_USER_ID + "=? AND " + COLUMN_TACHE_STATUT + "=0",
                new String[]{String.valueOf(userId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public int getCompletedTaskCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        int count = 0;
        Cursor cursor = db.query(TABLE_TACHES,
                new String[]{"COUNT(*)"},
                COLUMN_TACHE_USER_ID + "=? AND " + COLUMN_TACHE_STATUT + "=1",
                new String[]{String.valueOf(userId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public int getTotalTaskCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        int count = 0;
        Cursor cursor = db.query(TABLE_TACHES,
                new String[]{"COUNT(*)"},
                COLUMN_TACHE_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public int getDeadlineCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        int count = 0;
        Cursor cursor = db.query(TABLE_TACHES,
                new String[]{"COUNT(*)"},
                COLUMN_TACHE_USER_ID + "=? AND " + COLUMN_TACHE_STATUT + "=0 AND " + COLUMN_TACHE_DATE_ECHEANCE + " IS NOT NULL AND " + COLUMN_TACHE_DATE_ECHEANCE + " != ''",
                new String[]{String.valueOf(userId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public List<Matiere> getAllMatieres(int userId) {
        return getMatieresByUserId(userId);
    }

    public List<Tache> getAllTasks(int userId) {
        return getTachesByUserId(userId);
    }

    public List<Matiere> getTopMatieres(int userId, int limit) {
        List<Matiere> matieres = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_MATIERES,
                new String[]{COLUMN_MATIERE_ID, COLUMN_MATIERE_USER_ID, COLUMN_MATIERE_NOM, COLUMN_MATIERE_CODE, COLUMN_MATIERE_PROFESSEUR, COLUMN_MATIERE_COULEUR},
                COLUMN_MATIERE_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, COLUMN_MATIERE_NOM + " ASC",
                String.valueOf(limit));

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_ID));
                int uId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_USER_ID));
                String nom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_NOM));
                String code = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_CODE));
                String prof = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_PROFESSEUR));
                String couleur = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_COULEUR));

                matieres.add(new Matiere(id, uId, nom, code, prof, couleur));
            } while (cursor.moveToNext());

            cursor.close();
        }

        return matieres;
    }

    public List<Tache> getRecentTasks(int userId, int limit) {
        List<Tache> taches = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_TACHES,
                new String[]{COLUMN_TACHE_ID, COLUMN_TACHE_USER_ID, COLUMN_TACHE_MATIERE_ID, COLUMN_TACHE_TITRE, COLUMN_TACHE_DESCRIPTION, COLUMN_TACHE_DATE_ECHEANCE, COLUMN_TACHE_STATUT, COLUMN_TACHE_PRIORITE},
                COLUMN_TACHE_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, COLUMN_TACHE_STATUT + " ASC, " + COLUMN_TACHE_DATE_ECHEANCE + " ASC",
                String.valueOf(limit));

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TACHE_ID));
                int uId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TACHE_USER_ID));
                int mId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TACHE_MATIERE_ID));
                String titre = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TACHE_TITRE));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TACHE_DESCRIPTION));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TACHE_DATE_ECHEANCE));
                int statut = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TACHE_STATUT));
                String priorite = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TACHE_PRIORITE));

                taches.add(new Tache(id, uId, mId, titre, desc, date, statut, priorite));
            } while (cursor.moveToNext());

            cursor.close();
        }

        return taches;
    }

    // =========================================================================
    // CRUD MATIERES
    // =========================================================================

    public boolean insertMatiere(Matiere matiere) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_MATIERE_USER_ID, matiere.getUserId());
        values.put(COLUMN_MATIERE_NOM, matiere.getNom());
        values.put(COLUMN_MATIERE_CODE, matiere.getCode());
        values.put(COLUMN_MATIERE_PROFESSEUR, matiere.getProfesseur());
        values.put(COLUMN_MATIERE_COULEUR, matiere.getCouleur());

        long result = db.insert(TABLE_MATIERES, null, values);
        return result != -1;
    }

    public List<Matiere> getMatieresByUserId(int userId) {
        List<Matiere> matieres = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_MATIERES,
                new String[]{COLUMN_MATIERE_ID, COLUMN_MATIERE_USER_ID, COLUMN_MATIERE_NOM, COLUMN_MATIERE_CODE, COLUMN_MATIERE_PROFESSEUR, COLUMN_MATIERE_COULEUR},
                COLUMN_MATIERE_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, COLUMN_MATIERE_NOM + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_ID));
                int uId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_USER_ID));
                String nom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_NOM));
                String code = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_CODE));
                String prof = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_PROFESSEUR));
                String couleur = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_COULEUR));

                matieres.add(new Matiere(id, uId, nom, code, prof, couleur));
            } while (cursor.moveToNext());

            cursor.close();
        }

        return matieres;
    }

    public Matiere getMatiereById(int matiereId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Matiere matiere = null;

        Cursor cursor = db.query(TABLE_MATIERES,
                new String[]{COLUMN_MATIERE_ID, COLUMN_MATIERE_USER_ID, COLUMN_MATIERE_NOM, COLUMN_MATIERE_CODE, COLUMN_MATIERE_PROFESSEUR, COLUMN_MATIERE_COULEUR},
                COLUMN_MATIERE_ID + "=?",
                new String[]{String.valueOf(matiereId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_ID));
            int uId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_USER_ID));
            String nom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_NOM));
            String code = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_CODE));
            String prof = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_PROFESSEUR));
            String couleur = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATIERE_COULEUR));

            matiere = new Matiere(id, uId, nom, code, prof, couleur);
            cursor.close();
        }

        return matiere;
    }

    public boolean updateMatiere(Matiere matiere) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_MATIERE_NOM, matiere.getNom());
        values.put(COLUMN_MATIERE_CODE, matiere.getCode());
        values.put(COLUMN_MATIERE_PROFESSEUR, matiere.getProfesseur());
        values.put(COLUMN_MATIERE_COULEUR, matiere.getCouleur());

        int rows = db.update(TABLE_MATIERES, values, COLUMN_MATIERE_ID + "=?", new String[]{String.valueOf(matiere.getId())});
        return rows > 0;
    }

    public boolean deleteMatiere(int matiereId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_MATIERES, COLUMN_MATIERE_ID + "=?", new String[]{String.valueOf(matiereId)});
        return rows > 0;
    }

    // =========================================================================
    // CRUD TACHES
    // =========================================================================

    public boolean insertTache(Tache tache) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_TACHE_USER_ID, tache.getUserId());
        if (tache.getMatiereId() > 0) {
            values.put(COLUMN_TACHE_MATIERE_ID, tache.getMatiereId());
        }
        values.put(COLUMN_TACHE_TITRE, tache.getTitre());
        values.put(COLUMN_TACHE_DESCRIPTION, tache.getDescription());
        values.put(COLUMN_TACHE_DATE_ECHEANCE, tache.getDateEcheance());
        values.put(COLUMN_TACHE_STATUT, tache.getStatut());
        values.put(COLUMN_TACHE_PRIORITE, tache.getPriorite());

        long result = db.insert(TABLE_TACHES, null, values);
        return result != -1;
    }

    public List<Tache> getTachesByUserId(int userId) {
        List<Tache> taches = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_TACHES,
                new String[]{COLUMN_TACHE_ID, COLUMN_TACHE_USER_ID, COLUMN_TACHE_MATIERE_ID, COLUMN_TACHE_TITRE, COLUMN_TACHE_DESCRIPTION, COLUMN_TACHE_DATE_ECHEANCE, COLUMN_TACHE_STATUT, COLUMN_TACHE_PRIORITE},
                COLUMN_TACHE_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, COLUMN_TACHE_DATE_ECHEANCE + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TACHE_ID));
                int uId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TACHE_USER_ID));
                int mId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TACHE_MATIERE_ID));
                String titre = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TACHE_TITRE));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TACHE_DESCRIPTION));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TACHE_DATE_ECHEANCE));
                int statut = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TACHE_STATUT));
                String priorite = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TACHE_PRIORITE));

                taches.add(new Tache(id, uId, mId, titre, desc, date, statut, priorite));
            } while (cursor.moveToNext());

            cursor.close();
        }

        return taches;
    }

    public Tache getTaskById(int taskId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Tache tache = null;

        Cursor cursor = db.query(TABLE_TACHES,
                new String[]{COLUMN_TACHE_ID, COLUMN_TACHE_USER_ID, COLUMN_TACHE_MATIERE_ID, COLUMN_TACHE_TITRE, COLUMN_TACHE_DESCRIPTION, COLUMN_TACHE_DATE_ECHEANCE, COLUMN_TACHE_STATUT, COLUMN_TACHE_PRIORITE},
                COLUMN_TACHE_ID + "=?",
                new String[]{String.valueOf(taskId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TACHE_ID));
            int uId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TACHE_USER_ID));
            int mId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TACHE_MATIERE_ID));
            String titre = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TACHE_TITRE));
            String desc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TACHE_DESCRIPTION));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TACHE_DATE_ECHEANCE));
            int statut = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TACHE_STATUT));
            String priorite = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TACHE_PRIORITE));

            tache = new Tache(id, uId, mId, titre, desc, date, statut, priorite);
            cursor.close();
        }

        return tache;
    }

    public boolean updateTache(Tache tache) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        if (tache.getMatiereId() > 0) {
            values.put(COLUMN_TACHE_MATIERE_ID, tache.getMatiereId());
        } else {
            values.putNull(COLUMN_TACHE_MATIERE_ID);
        }
        values.put(COLUMN_TACHE_TITRE, tache.getTitre());
        values.put(COLUMN_TACHE_DESCRIPTION, tache.getDescription());
        values.put(COLUMN_TACHE_DATE_ECHEANCE, tache.getDateEcheance());
        values.put(COLUMN_TACHE_STATUT, tache.getStatut());
        values.put(COLUMN_TACHE_PRIORITE, tache.getPriorite());

        int rows = db.update(TABLE_TACHES, values, COLUMN_TACHE_ID + "=?", new String[]{String.valueOf(tache.getId())});
        return rows > 0;
    }

    public boolean updateTacheStatut(int tacheId, int statut) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TACHE_STATUT, statut);

        int rows = db.update(TABLE_TACHES, values, COLUMN_TACHE_ID + "=?", new String[]{String.valueOf(tacheId)});
        return rows > 0;
    }

    public boolean deleteTache(int tacheId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_TACHES, COLUMN_TACHE_ID + "=?", new String[]{String.valueOf(tacheId)});
        return rows > 0;
    }

    // =========================================================================
    // CRUD SEANCES (Emploi du temps)
    // =========================================================================

    public boolean insertSeance(Seance seance) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_SEANCE_USER_ID, seance.getUserId());
        values.put(COLUMN_SEANCE_MATIERE_ID, seance.getMatiereId());
        values.put(COLUMN_SEANCE_JOUR, seance.getJour());
        values.put(COLUMN_SEANCE_HEURE_DEBUT, seance.getHeureDebut());
        values.put(COLUMN_SEANCE_HEURE_FIN, seance.getHeureFin());
        values.put(COLUMN_SEANCE_SALLE, seance.getSalle());

        long result = db.insert(TABLE_SEANCES, null, values);
        return result != -1;
    }

    public List<Seance> getSeancesByDay(int userId, String jour) {
        List<Seance> seances = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_SEANCES,
                new String[]{COLUMN_SEANCE_ID, COLUMN_SEANCE_USER_ID, COLUMN_SEANCE_MATIERE_ID, COLUMN_SEANCE_JOUR, COLUMN_SEANCE_HEURE_DEBUT, COLUMN_SEANCE_HEURE_FIN, COLUMN_SEANCE_SALLE},
                COLUMN_SEANCE_USER_ID + "=? AND " + COLUMN_SEANCE_JOUR + "=?",
                new String[]{String.valueOf(userId), jour},
                null, null, COLUMN_SEANCE_HEURE_DEBUT + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_ID));
                int uId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_USER_ID));
                int mId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_MATIERE_ID));
                String j = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_JOUR));
                String hDebut = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_HEURE_DEBUT));
                String hFin = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_HEURE_FIN));
                String salle = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_SALLE));

                seances.add(new Seance(id, uId, mId, j, hDebut, hFin, salle));
            } while (cursor.moveToNext());

            cursor.close();
        }

        return seances;
    }

    public Seance getSeanceById(int seanceId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Seance seance = null;

        Cursor cursor = db.query(TABLE_SEANCES,
                new String[]{COLUMN_SEANCE_ID, COLUMN_SEANCE_USER_ID, COLUMN_SEANCE_MATIERE_ID, COLUMN_SEANCE_JOUR, COLUMN_SEANCE_HEURE_DEBUT, COLUMN_SEANCE_HEURE_FIN, COLUMN_SEANCE_SALLE},
                COLUMN_SEANCE_ID + "=?",
                new String[]{String.valueOf(seanceId)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_ID));
            int uId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_USER_ID));
            int mId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_MATIERE_ID));
            String j = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_JOUR));
            String hDebut = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_HEURE_DEBUT));
            String hFin = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_HEURE_FIN));
            String salle = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SEANCE_SALLE));

            seance = new Seance(id, uId, mId, j, hDebut, hFin, salle);
            cursor.close();
        }

        return seance;
    }

    public boolean updateSeance(Seance seance) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_SEANCE_MATIERE_ID, seance.getMatiereId());
        values.put(COLUMN_SEANCE_JOUR, seance.getJour());
        values.put(COLUMN_SEANCE_HEURE_DEBUT, seance.getHeureDebut());
        values.put(COLUMN_SEANCE_HEURE_FIN, seance.getHeureFin());
        values.put(COLUMN_SEANCE_SALLE, seance.getSalle());

        int rows = db.update(TABLE_SEANCES, values, COLUMN_SEANCE_ID + "=?", new String[]{String.valueOf(seance.getId())});
        return rows > 0;
    }

    public boolean deleteSeance(int seanceId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_SEANCES, COLUMN_SEANCE_ID + "=?", new String[]{String.valueOf(seanceId)});
        return rows > 0;
    }

    // =========================================================================
    // CRUD NOTES
    // =========================================================================

    public boolean insertNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NOTE_USER_ID, note.getUserId());
        values.put(COLUMN_NOTE_MATIERE_ID, note.getMatiereId());
        values.put(COLUMN_NOTE_VALEUR, note.getValeur());
        values.put(COLUMN_NOTE_COEFFICIENT, note.getCoefficient());
        values.put(COLUMN_NOTE_TYPE_EXAMEN, note.getTypeExamen());

        long result = db.insert(TABLE_NOTES, null, values);
        return result != -1;
    }

    public List<Note> getNotesByUserId(int userId) {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_NOTES,
                new String[]{COLUMN_NOTE_ID, COLUMN_NOTE_USER_ID, COLUMN_NOTE_MATIERE_ID, COLUMN_NOTE_VALEUR, COLUMN_NOTE_COEFFICIENT, COLUMN_NOTE_TYPE_EXAMEN},
                COLUMN_NOTE_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, COLUMN_NOTE_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_ID));
                int uId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_USER_ID));
                int mId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_MATIERE_ID));
                double valeur = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_NOTE_VALEUR));
                double coef = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_NOTE_COEFFICIENT));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_TYPE_EXAMEN));

                notes.add(new Note(id, uId, mId, valeur, coef, type));
            } while (cursor.moveToNext());

            cursor.close();
        }

        return notes;
    }

    public boolean deleteNote(int noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_NOTES, COLUMN_NOTE_ID + "=?", new String[]{String.valueOf(noteId)});
        return rows > 0;
    }
}