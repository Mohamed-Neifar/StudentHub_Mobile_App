package com.example.tp_4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileName, tvProfileEmail, tvProfileTotalSubjects, tvProfileCompletedTasks, btnDeleteAccountProfile;
    private EditText etProfileNom, etProfilePrenom, etProfileEmail, etProfilePassword;
    private Button btnUpdateProfile, btnLogoutProfile;
    private FrameLayout btnBack;

    private DatabaseHelper dbHelper;
    private int userId = -1;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileTotalSubjects = findViewById(R.id.tvProfileTotalSubjects);
        tvProfileCompletedTasks = findViewById(R.id.tvProfileCompletedTasks);
        btnDeleteAccountProfile = findViewById(R.id.btnDeleteAccountProfile);

        etProfileNom = findViewById(R.id.etProfileNom);
        etProfilePrenom = findViewById(R.id.etProfilePrenom);
        etProfileEmail = findViewById(R.id.etProfileEmail);
        etProfilePassword = findViewById(R.id.etProfilePassword);

        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        btnLogoutProfile = findViewById(R.id.btnLogoutProfile);
        btnBack = findViewById(R.id.btnBack);

        userId = UserSession.getUserId(this);
        userEmail = UserSession.getUserEmail(this);
        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = getIntent().getStringExtra("USER_EMAIL");
        }
        if (userId <= 0 && userEmail != null) {
            userId = dbHelper.getUserIdByEmail(userEmail);
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        btnUpdateProfile.setOnClickListener(v -> enregistrerModifications());

        btnLogoutProfile.setOnClickListener(v -> deconnecter());

        if (btnDeleteAccountProfile != null) {
            btnDeleteAccountProfile.setOnClickListener(v -> confirmerSuppressionCompte());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerProfil();
    }

    private void chargerProfil() {
        userId = UserSession.getUserId(this);
        if (userId <= 0 && userEmail != null) {
            userId = dbHelper.getUserIdByEmail(userEmail);
        }

        if (userId <= 0) {
            userId = 1; // Fallback for dev testing
        }

        User user = dbHelper.getUserById(userId);
        if (user != null) {
            String fullName = user.getPrenom() + " " + user.getNom();
            tvProfileName.setText(fullName.trim());
            tvProfileEmail.setText(user.getEmail());

            etProfileNom.setText(user.getNom());
            etProfilePrenom.setText(user.getPrenom());
            etProfileEmail.setText(user.getEmail());
        }

        // Stats
        int subjectCount = dbHelper.getSubjectCount(userId);
        int completedTasks = dbHelper.getCompletedTaskCount(userId);
        int totalTasks = dbHelper.getTotalTaskCount(userId);

        tvProfileTotalSubjects.setText(subjectCount + " matières");
        tvProfileCompletedTasks.setText(completedTasks + " / " + totalTasks);
    }

    private void enregistrerModifications() {
        String nom = etProfileNom.getText().toString().trim();
        String prenom = etProfilePrenom.getText().toString().trim();
        String newPassword = etProfilePassword.getText().toString().trim();

        if (nom.isEmpty() || prenom.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir le nom et le prénom !", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean miseAJour = dbHelper.updateUser(userId, nom, prenom, newPassword);

        if (miseAJour) {
            UserSession.saveSession(this, userId, etProfileEmail.getText().toString(), prenom);
            Toast.makeText(this, "Profil mis à jour avec succès !", Toast.LENGTH_SHORT).show();
            etProfilePassword.setText(""); // Clear password box
            chargerProfil();
        } else {
            Toast.makeText(this, "Échec de la mise à jour du profil.", Toast.LENGTH_SHORT).show();
        }
    }

    private void deconnecter() {
        UserSession.clearSession(this);
        Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        startActivity(intent);
        finishAffinity();
    }

    private void confirmerSuppressionCompte() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer mon compte")
                .setMessage("Êtes-vous sûr de vouloir supprimer définitivement votre compte ? Toutes vos matières et tâches seront effacées.")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    boolean supprime = dbHelper.deleteUser(userId);
                    if (supprime) {
                        UserSession.clearSession(this);
                        Toast.makeText(this, "Compte supprimé avec succès.", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finishAffinity();
                    } else {
                        Toast.makeText(this, "Échec de la suppression du compte.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}