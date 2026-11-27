package com.example.tp_4;

import android.app.DatePickerDialog;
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

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTitreTask, etDescriptionTask;
    private TextView tvDateEcheanceTask;
    private RelativeLayout btnPickDate;
    private Spinner spPrioriteTask, spMatiereTask;
    private Button btnSaveTask;
    private FrameLayout btnBack;

    private DatabaseHelper dbHelper;
    private List<Matiere> matiereList = new ArrayList<>();
    private String userEmail;
    private int userId = -1;
    private int editingTaskId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        // Window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        etTitreTask = findViewById(R.id.etTitreTask);
        etDescriptionTask = findViewById(R.id.etDescriptionTask);
        tvDateEcheanceTask = findViewById(R.id.tvDateEcheanceTask);
        btnPickDate = findViewById(R.id.btnPickDate);
        spPrioriteTask = findViewById(R.id.spPrioriteTask);
        spMatiereTask = findViewById(R.id.spMatiereTask);
        btnSaveTask = findViewById(R.id.btnSaveTask);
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

        // DatePicker Listener
        if (btnPickDate != null) {
            btnPickDate.setOnClickListener(v -> showDatePickerDialog());
        }

        // Populate Priority Spinner
        setupPrioritySpinner();

        // Populate Subject Spinner from SQLite
        setupSubjectSpinner();

        // Check for edit mode
        if (getIntent().hasExtra("TASK_ID")) {
            editingTaskId = getIntent().getIntExtra("TASK_ID", -1);
            Tache t = dbHelper.getTaskById(editingTaskId);
            if (t != null) {
                etTitreTask.setText(t.getTitre());
                etDescriptionTask.setText(t.getDescription());
                tvDateEcheanceTask.setText(t.getDateEcheance());
                btnSaveTask.setText("Enregistrer les modifications");

                if ("Haute".equalsIgnoreCase(t.getPriorite())) {
                    spPrioriteTask.setSelection(0);
                } else if ("Basse".equalsIgnoreCase(t.getPriorite())) {
                    spPrioriteTask.setSelection(2);
                } else {
                    spPrioriteTask.setSelection(1);
                }

                if (t.getMatiereId() > 0) {
                    for (int i = 0; i < matiereList.size(); i++) {
                        if (matiereList.get(i).getId() == t.getMatiereId()) {
                            spMatiereTask.setSelection(i + 1);
                            break;
                        }
                    }
                }
            }
        }

        // Save Action Listener
        btnSaveTask.setOnClickListener(v -> enregistrerTache());
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(AddTaskActivity.this,
                (view, yearSelected, monthSelected, daySelected) -> {
                    String dateFormatted = String.format(Locale.US, "%02d/%02d/%04d", daySelected, monthSelected + 1, yearSelected);
                    tvDateEcheanceTask.setText(dateFormatted);
                }, year, month, day);

        datePickerDialog.show();
    }

    private void setupPrioritySpinner() {
        String[] priorites = new String[]{"Haute", "Moyenne", "Basse"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorites);
        spPrioriteTask.setAdapter(adapter);
        spPrioriteTask.setSelection(1); // Default to "Moyenne"
    }

    private void setupSubjectSpinner() {
        userId = UserSession.getUserId(this);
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
            Toast.makeText(this, "Conseil : Vous pouvez ajouter vos matières dans le module Matières.", Toast.LENGTH_LONG).show();
        } else {
            names.add("Sélectionner une matière (Optionnel)");
            for (Matiere m : matiereList) {
                names.add(m.getNom() + (m.getCode() != null && !m.getCode().isEmpty() ? " (" + m.getCode() + ")" : ""));
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names);
        spMatiereTask.setAdapter(adapter);
    }

    private void enregistrerTache() {
        String titre = etTitreTask.getText().toString().trim();
        String description = etDescriptionTask.getText().toString().trim();
        String dateEcheance = tvDateEcheanceTask.getText().toString().trim();
        String priorite = spPrioriteTask.getSelectedItem() != null ? spPrioriteTask.getSelectedItem().toString() : "Moyenne";

        if (titre.isEmpty()) {
            Toast.makeText(this, "Veuillez saisir le titre de la tâche !", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dateEcheance.isEmpty() || dateEcheance.startsWith("Cliquez")) {
            Toast.makeText(this, "Veuillez choisir une date d'échéance !", Toast.LENGTH_SHORT).show();
            return;
        }

        int matiereId = 0;
        int selectedSubjectPosition = spMatiereTask.getSelectedItemPosition();
        if (!matiereList.isEmpty() && selectedSubjectPosition > 0 && selectedSubjectPosition - 1 < matiereList.size()) {
            matiereId = matiereList.get(selectedSubjectPosition - 1).getId();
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

        if (editingTaskId > 0) {
            Tache existing = dbHelper.getTaskById(editingTaskId);
            int currentStatus = existing != null ? existing.getStatut() : 0;

            Tache updated = new Tache(editingTaskId, userId, matiereId, titre, description, dateEcheance, currentStatus, priorite);
            boolean estModifie = dbHelper.updateTache(updated);

            if (estModifie) {
                Toast.makeText(this, "Tâche modifiée avec succès !", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Échec de la modification.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Tache nouvelleTache = new Tache(userId, matiereId, titre, description, dateEcheance, 0, priorite);
            boolean estInsere = dbHelper.insertTache(nouvelleTache);

            if (estInsere) {
                Toast.makeText(this, "Tâche ajoutée avec succès !", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Échec de l'ajout de la tâche.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}