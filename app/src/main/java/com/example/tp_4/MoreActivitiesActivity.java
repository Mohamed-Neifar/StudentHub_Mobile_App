package com.example.tp_4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MoreActivitiesActivity extends AppCompatActivity {

    private FrameLayout btnBack;
    private LinearLayout cardPlanning, cardPomodoro, cardGrades, cardNotifications, cardAbsences, cardAbout;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_more_activities);

        // Adjust for status bar / window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        userEmail = getIntent().getStringExtra("USER_EMAIL");

        btnBack = findViewById(R.id.btnBack);
        cardPlanning = findViewById(R.id.cardPlanning);
        cardPomodoro = findViewById(R.id.cardPomodoro);
        cardGrades = findViewById(R.id.cardGrades);
        cardNotifications = findViewById(R.id.cardNotifications);
        cardAbsences = findViewById(R.id.cardAbsences);
        cardAbout = findViewById(R.id.cardAbout);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Card 1: Planning / Emploi du temps
        if (cardPlanning != null) {
            cardPlanning.setOnClickListener(v -> {
                Intent intent = new Intent(MoreActivitiesActivity.this, EmploiDuTempsActivity.class);
                if (userEmail != null) intent.putExtra("USER_EMAIL", userEmail);
                startActivity(intent);
            });
        }

        // Card 2: Focus & Pomodoro
        if (cardPomodoro != null) {
            cardPomodoro.setOnClickListener(v -> {
                Intent intent = new Intent(MoreActivitiesActivity.this, PomodoroActivity.class);
                if (userEmail != null) intent.putExtra("USER_EMAIL", userEmail);
                startActivity(intent);
            });
        }

        // Card 3: Notes & Moyennes
        if (cardGrades != null) {
            cardGrades.setOnClickListener(v ->
                    Toast.makeText(this, "Module Notes & Moyennes bientôt disponible", Toast.LENGTH_SHORT).show()
            );
        }

        // Card 4: Notifications
        if (cardNotifications != null) {
            cardNotifications.setOnClickListener(v ->
                    Toast.makeText(this, "Notifications (Bientôt disponible)", Toast.LENGTH_SHORT).show()
            );
        }

        // Card 5: Absences
        if (cardAbsences != null) {
            cardAbsences.setOnClickListener(v ->
                    Toast.makeText(this, "Module Absences bientôt disponible", Toast.LENGTH_SHORT).show()
            );
        }

        // Card 6: À propos & Aide
        if (cardAbout != null) {
            cardAbout.setOnClickListener(v -> showAboutDialog());
        }
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("À propos de StudentHub 🎓")
                .setMessage("StudentHub v1.0\n\nVotre assistant académique intelligent pour gérer vos cours, devoirs, emploi du temps et sessions de révision Pomodoro avec efficacité.")
                .setPositiveButton("Fermer", null)
                .show();
    }
}