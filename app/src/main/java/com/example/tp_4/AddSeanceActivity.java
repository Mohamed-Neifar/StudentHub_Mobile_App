package com.example.tp_4;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddSeanceActivity extends AppCompatActivity {

    private Spinner spJourSeance, spMatiereSeance;
    private TextView tvTimeDebut, tvTimeFin;
    private RelativeLayout btnTimeDebut, btnTimeFin;
    private EditText etSalleSeance;
    private Button btnSaveSeance;
    private FrameLayout btnBack;

    private DatabaseHelper dbHelper;
    private List<Matiere> matiereList = new ArrayList<>();
    private final String[] days = new String[]{"Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi"};
    private int userId = -1;
    private String userEmail;
    private int editingSeanceId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_seance);

        // Window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        spJourSeance = findViewById(R.id.spJourSeance);
        spMatiereSeance = findViewById(R.id.spMatiereSeance);
        tvTimeDebut = findViewById(R.id.tvTimeDebut);
        tvTimeFin = findViewById(R.id.tvTimeFin);
        btnTimeDebut = findViewById(R.id.btnTimeDebut);
        btnTimeFin = findViewById(R.id.btnTimeFin);
        etSalleSeance = findViewById(R.id.etSalleSeance);
        btnSaveSeance = findViewById(R.id.btnSaveSeance);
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

        // Setup Spinners
        setupDaySpinner();
        setupSubjectSpinner();

        // TimePickerDialog Listeners
        if (btnTimeDebut != null) {
            btnTimeDebut.setOnClickListener(v -> showTimePickerDialog(true));
        }
        if (btnTimeFin != null) {
            btnTimeFin.setOnClickListener(v -> showTimePickerDialog(false));
        }

        // Pre-select Day if passed from Intent
        String passedDay = getIntent().getStringExtra("JOUR");
        if (passedDay != null) {
            for (int i = 0; i < days.length; i++) {
                if (days[i].equalsIgnoreCase(passedDay)) {
                    spJourSeance.setSelection(i);
                    break;
                }
            }
        }

        // Check for edit mode
        if (getIntent().hasExtra("SEANCE_ID")) {
            editingSeanceId = getIntent().getIntExtra("SEANCE_ID", -1);
            Seance s = dbHelper.getSeanceById(editingSeanceId);
            if (s != null) {
                tvTimeDebut.setText(s.getHeureDebut());
                tvTimeFin.setText(s.getHeureFin());
                etSalleSeance.setText(s.getSalle());
                btnSaveSeance.setText("Enregistrer les modifications");

                for (int i = 0; i < days.length; i++) {
                    if (days[i].equalsIgnoreCase(s.getJour())) {
                        spJourSeance.setSelection(i);
                        break;
                    }
                }

                if (s.getMatiereId() > 0) {
                    for (int i = 0; i < matiereList.size(); i++) {
                        if (matiereList.get(i).getId() == s.getMatiereId()) {
                            spMatiereSeance.setSelection(i + 1);
                            break;
                        }
                    }
                }
            }
        }

        btnSaveSeance.setOnClickListener(v -> enregistrerSeance());
    }

    private void setupDaySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, days);
        spJourSeance.setAdapter(adapter);
    }

    private void setupSubjectSpinner() {
        if (userId <= 0 && userEmail != null) {
            userId = dbHelper.getUserIdByEmail(userEmail);
        }

        if (userId > 0) {
            matiereList = dbHelper.getAllMatieres(userId);
        } else {
            matiereList = new ArrayList<>();
        }

        List<String> names = new ArrayList<>();
        if (matiereList.isEmpty()) {
            names.add("Aucune matière trouvée");
            Toast.makeText(this, "Veuillez d'abord créer des matières dans le module Matières.", Toast.LENGTH_LONG).show();
        } else {
            names.add("Sélectionner une matière");
            for (Matiere m : matiereList) {
                names.add(m.getNom() + (m.getCode() != null && !m.getCode().isEmpty() ? " (" + m.getCode() + ")" : ""));
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names);
        spMatiereSeance.setAdapter(adapter);
    }

    private void showTimePickerDialog(boolean isStart) {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minuteOfHour) -> {
                    String formattedTime = String.format(Locale.US, "%02d:%02d", hourOfDay, minuteOfHour);
                    if (isStart) {
                        tvTimeDebut.setText(formattedTime);
                    } else {
                        tvTimeFin.setText(formattedTime);
                    }
                }, hour, minute, true);

        timePickerDialog.show();
    }

    private void enregistrerSeance() {
        String jour = spJourSeance.getSelectedItem() != null ? spJourSeance.getSelectedItem().toString() : "Lundi";
        String heureDebut = tvTimeDebut.getText().toString().trim();
        String heureFin = tvTimeFin.getText().toString().trim();
        String salle = etSalleSeance.getText().toString().trim();

        if (spMatiereSeance.getSelectedItemPosition() <= 0 || matiereList.isEmpty()) {
            Toast.makeText(this, "Veuillez sélectionner une matière !", Toast.LENGTH_SHORT).show();
            return;
        }

        int matiereId = matiereList.get(spMatiereSeance.getSelectedItemPosition() - 1).getId();

        if (heureDebut.isEmpty() || heureDebut.contains("Cliquer")) {
            Toast.makeText(this, "Veuillez choisir l'heure de début !", Toast.LENGTH_SHORT).show();
            return;
        }

        if (heureFin.isEmpty() || heureFin.contains("Cliquer")) {
            Toast.makeText(this, "Veuillez choisir l'heure de fin !", Toast.LENGTH_SHORT).show();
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

        if (editingSeanceId > 0) {
            Seance updated = new Seance(editingSeanceId, userId, matiereId, jour, heureDebut, heureFin, salle);
            boolean modifie = dbHelper.updateSeance(updated);
            if (modifie) {
                Toast.makeText(this, "Séance de cours modifiée avec succès !", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Échec de la modification.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Seance nouvelle = new Seance(userId, matiereId, jour, heureDebut, heureFin, salle);
            boolean insere = dbHelper.insertSeance(nouvelle);
            if (insere) {
                Toast.makeText(this, "Séance de cours ajoutée avec succès !", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Échec de l'ajout.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}