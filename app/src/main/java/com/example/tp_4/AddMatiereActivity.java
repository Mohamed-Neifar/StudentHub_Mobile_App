package com.example.tp_4;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AddMatiereActivity extends AppCompatActivity {

    private EditText etNomMatiere, etCodeMatiere, etProfesseurMatiere;
    private Button btnSaveMatiere;
    private FrameLayout btnBack;
    private View colorBlue, colorGreen, colorPurple, colorRed, colorOrange, colorTeal;

    private DatabaseHelper dbHelper;
    private String selectedColorHex = "#0066FF"; // Default Blue
    private String userEmail;
    private int userId = -1;
    private int editingMatiereId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_matiere);

        // Window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        etNomMatiere = findViewById(R.id.etNomMatiere);
        etCodeMatiere = findViewById(R.id.etCodeMatiere);
        etProfesseurMatiere = findViewById(R.id.etProfesseurMatiere);
        btnSaveMatiere = findViewById(R.id.btnSaveMatiere);
        btnBack = findViewById(R.id.btnBack);

        colorBlue = findViewById(R.id.colorBlue);
        colorGreen = findViewById(R.id.colorGreen);
        colorPurple = findViewById(R.id.colorPurple);
        colorRed = findViewById(R.id.colorRed);
        colorOrange = findViewById(R.id.colorOrange);
        colorTeal = findViewById(R.id.colorTeal);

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

        setupColorSelection();

        // Check for edit mode
        if (getIntent().hasExtra("MATIERE_ID")) {
            editingMatiereId = getIntent().getIntExtra("MATIERE_ID", -1);
            Matiere m = dbHelper.getMatiereById(editingMatiereId);
            if (m != null) {
                etNomMatiere.setText(m.getNom());
                etCodeMatiere.setText(m.getCode());
                etProfesseurMatiere.setText(m.getProfesseur());
                selectedColorHex = m.getCouleur();
                btnSaveMatiere.setText("Enregistrer les modifications");
            }
        }

        btnSaveMatiere.setOnClickListener(v -> enregistrerMatiere());
    }

    private void setupColorSelection() {
        View[] colors = new View[]{colorBlue, colorGreen, colorPurple, colorRed, colorOrange, colorTeal};
        String[] hexes = new String[]{"#0066FF", "#10B981", "#8B5CF6", "#EF4444", "#F59E0B", "#14B8A6"};

        for (int i = 0; i < colors.length; i++) {
            final int index = i;
            if (colors[i] != null) {
                colors[i].setOnClickListener(v -> {
                    selectedColorHex = hexes[index];
                    for (View colorView : colors) {
                        if (colorView != null) {
                            colorView.setScaleX(1.0f);
                            colorView.setScaleY(1.0f);
                            colorView.setAlpha(0.6f);
                        }
                    }
                    v.setScaleX(1.25f);
                    v.setScaleY(1.25f);
                    v.setAlpha(1.0f);
                });
            }
        }

        // Highlight default
        if (colorBlue != null) {
            colorBlue.setScaleX(1.25f);
            colorBlue.setScaleY(1.25f);
            colorBlue.setAlpha(1.0f);
        }
    }

    private void enregistrerMatiere() {
        String nom = etNomMatiere.getText().toString().trim();
        String code = etCodeMatiere.getText().toString().trim();
        String professeur = etProfesseurMatiere.getText().toString().trim();

        if (nom.isEmpty()) {
            Toast.makeText(this, "Veuillez saisir le nom de la matière !", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userId <= 0) {
            userId = UserSession.getUserId(this);
        }
        if (userId <= 0 && userEmail != null) {
            userId = dbHelper.getUserIdByEmail(userEmail);
        }

        if (userId <= 0) {
            userId = 1;
        }

        if (editingMatiereId > 0) {
            Matiere updated = new Matiere(editingMatiereId, userId, nom, code, professeur, selectedColorHex);
            boolean estModifie = dbHelper.updateMatiere(updated);
            if (estModifie) {
                Toast.makeText(this, "Matière modifiée avec succès !", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Échec de la modification.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Matiere nouvelleMatiere = new Matiere(userId, nom, code, professeur, selectedColorHex);
            boolean estInsere = dbHelper.insertMatiere(nouvelleMatiere);

            if (estInsere) {
                Toast.makeText(this, "Matière ajoutée avec succès !", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Échec de l'ajout de la matière.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}