package com.example.tp_4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class TaskListActivity extends AppCompatActivity implements TaskAdapter.OnTaskActionListener {

    private RecyclerView rvTasks;
    private TextView tvEmptyTasks;
    private FloatingActionButton fabAddTask;
    private FrameLayout btnBack;
    private SearchView searchViewTask;
    private Spinner spFilterPriority, spFilterStatus;

    private DatabaseHelper dbHelper;
    private TaskAdapter adapter;
    private List<Tache> fullTaskList = new ArrayList<>();
    private List<Tache> displayTaskList = new ArrayList<>();
    private String userEmail;
    private int userId = -1;
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);

        // Window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        rvTasks = findViewById(R.id.rvTasks);
        tvEmptyTasks = findViewById(R.id.tvEmptyTasks);
        fabAddTask = findViewById(R.id.fabAddTask);
        btnBack = findViewById(R.id.btnBack);

        searchViewTask = findViewById(R.id.searchViewTask);
        spFilterPriority = findViewById(R.id.spFilterPriority);
        spFilterStatus = findViewById(R.id.spFilterStatus);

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

        // Setup RecyclerView
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this, displayTaskList, this);
        rvTasks.setAdapter(adapter);

        // Setup Filters
        setupFilters();

        // FAB Click -> Open AddTaskActivity
        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(TaskListActivity.this, AddTaskActivity.class);
            if (userEmail != null) {
                intent.putExtra("USER_EMAIL", userEmail);
            }
            startActivity(intent);
        });
    }

    private void setupFilters() {
        // Priority Spinner Filter
        String[] priorities = new String[]{"Toutes", "Haute", "Moyenne", "Basse"};
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorities);
        spFilterPriority.setAdapter(priorityAdapter);

        // Status Spinner Filter
        String[] statuses = new String[]{"Tous", "En cours", "Terminées"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses);
        spFilterStatus.setAdapter(statusAdapter);

        // Spinner Listeners
        AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                appliquerFiltres();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        };

        spFilterPriority.setOnItemSelectedListener(filterListener);
        spFilterStatus.setOnItemSelectedListener(filterListener);

        // SearchView Listener
        if (searchViewTask != null) {
            searchViewTask.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    searchQuery = query != null ? query : "";
                    appliquerFiltres();
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    searchQuery = newText != null ? newText : "";
                    appliquerFiltres();
                    return true;
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerTaches();
    }

    private void chargerTaches() {
        userId = UserSession.getUserId(this);
        if (userId <= 0 && userEmail != null) {
            userId = dbHelper.getUserIdByEmail(userEmail);
        }

        if (userId > 0) {
            fullTaskList = dbHelper.getAllTasks(userId);
        } else {
            fullTaskList = new ArrayList<>();
        }

        appliquerFiltres();
    }

    private void appliquerFiltres() {
        String query = searchQuery.toLowerCase().trim();
        String selectedPriority = spFilterPriority.getSelectedItem() != null ? spFilterPriority.getSelectedItem().toString() : "Toutes";
        String selectedStatus = spFilterStatus.getSelectedItem() != null ? spFilterStatus.getSelectedItem().toString() : "Tous";

        List<Tache> filtered = new ArrayList<>();

        for (Tache t : fullTaskList) {
            // Search query filter
            boolean matchesQuery = query.isEmpty() ||
                    (t.getTitre() != null && t.getTitre().toLowerCase().contains(query)) ||
                    (t.getDescription() != null && t.getDescription().toLowerCase().contains(query));

            // Priority filter
            boolean matchesPriority = "Toutes".equalsIgnoreCase(selectedPriority) ||
                    selectedPriority.equalsIgnoreCase(t.getPriorite());

            // Status filter
            boolean matchesStatus = "Tous".equalsIgnoreCase(selectedStatus) ||
                    ("En cours".equalsIgnoreCase(selectedStatus) && t.getStatut() == 0) ||
                    ("Terminées".equalsIgnoreCase(selectedStatus) && t.getStatut() == 1);

            if (matchesQuery && matchesPriority && matchesStatus) {
                filtered.add(t);
            }
        }

        displayTaskList = filtered;

        if (displayTaskList.isEmpty()) {
            tvEmptyTasks.setVisibility(View.VISIBLE);
            rvTasks.setVisibility(View.GONE);
        } else {
            tvEmptyTasks.setVisibility(View.GONE);
            rvTasks.setVisibility(View.VISIBLE);
            adapter.setTaskList(displayTaskList);
        }
    }

    @Override
    public void onTaskStatutChanged(Tache task, boolean isCompleted) {
        boolean updated = dbHelper.updateTacheStatut(task.getId(), isCompleted ? 1 : 0);
        if (updated) {
            task.setStatut(isCompleted ? 1 : 0);
            Toast.makeText(this, isCompleted ? "Tâche marquée comme terminée !" : "Tâche marquée comme en cours !", Toast.LENGTH_SHORT).show();
            chargerTaches();
        }
    }

    @Override
    public void onTaskEdit(Tache task) {
        Intent intent = new Intent(TaskListActivity.this, AddTaskActivity.class);
        intent.putExtra("TASK_ID", task.getId());
        if (userEmail != null) {
            intent.putExtra("USER_EMAIL", userEmail);
        }
        startActivity(intent);
    }

    @Override
    public void onTaskDelete(Tache task) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la tâche")
                .setMessage("Voulez-vous vraiment supprimer la tâche \"" + task.getTitre() + "\" ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    boolean estSupprime = dbHelper.deleteTache(task.getId());
                    if (estSupprime) {
                        Toast.makeText(this, "Tâche supprimée !", Toast.LENGTH_SHORT).show();
                        chargerTaches();
                    } else {
                        Toast.makeText(this, "Échec de la suppression.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}