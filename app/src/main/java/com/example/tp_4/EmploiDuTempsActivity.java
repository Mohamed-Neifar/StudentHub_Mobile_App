package com.example.tp_4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class EmploiDuTempsActivity extends AppCompatActivity implements SeanceAdapter.OnSeanceActionListener {

    private TabLayout tabDays;
    private RecyclerView rvSeances;
    private TextView tvEmptySeances;
    private FloatingActionButton fabAddSeance;
    private FrameLayout btnBack;

    private DatabaseHelper dbHelper;
    private SeanceAdapter adapter;
    private List<Seance> seanceList = new ArrayList<>();
    private final String[] days = new String[]{"Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi"};
    private String selectedDay = "Lundi";
    private int userId = -1;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emploi_du_temps);

        // Window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        tabDays = findViewById(R.id.tabDays);
        rvSeances = findViewById(R.id.rvSeances);
        tvEmptySeances = findViewById(R.id.tvEmptySeances);
        fabAddSeance = findViewById(R.id.fabAddSeance);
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

        // Setup Tabs
        setupDayTabs();

        // Setup RecyclerView
        rvSeances.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SeanceAdapter(this, seanceList, this);
        rvSeances.setAdapter(adapter);

        // FAB Click -> AddSeanceActivity
        fabAddSeance.setOnClickListener(v -> {
            Intent intent = new Intent(EmploiDuTempsActivity.this, AddSeanceActivity.class);
            intent.putExtra("JOUR", selectedDay);
            if (userEmail != null) {
                intent.putExtra("USER_EMAIL", userEmail);
            }
            startActivity(intent);
        });
    }

    private void setupDayTabs() {
        tabDays.removeAllTabs();
        for (String day : days) {
            tabDays.addTab(tabDays.newTab().setText(day));
        }

        tabDays.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() >= 0 && tab.getPosition() < days.length) {
                    selectedDay = days[tab.getPosition()];
                    chargerSeancesDuJour();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerSeancesDuJour();
    }

    private void chargerSeancesDuJour() {
        userId = UserSession.getUserId(this);
        if (userId <= 0 && userEmail != null) {
            userId = dbHelper.getUserIdByEmail(userEmail);
        }

        if (userId > 0) {
            seanceList = dbHelper.getSeancesByDay(userId, selectedDay);
        } else {
            seanceList = new ArrayList<>();
        }

        if (seanceList.isEmpty()) {
            tvEmptySeances.setVisibility(View.VISIBLE);
            rvSeances.setVisibility(View.GONE);
        } else {
            tvEmptySeances.setVisibility(View.GONE);
            rvSeances.setVisibility(View.VISIBLE);
            adapter.setSeanceList(seanceList);
        }
    }

    @Override
    public void onSeanceEdit(Seance seance) {
        Intent intent = new Intent(EmploiDuTempsActivity.this, AddSeanceActivity.class);
        intent.putExtra("SEANCE_ID", seance.getId());
        if (userEmail != null) {
            intent.putExtra("USER_EMAIL", userEmail);
        }
        startActivity(intent);
    }

    @Override
    public void onSeanceDelete(Seance seance) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer le cours")
                .setMessage("Voulez-vous vraiment supprimer cette séance de cours ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    boolean estSupprime = dbHelper.deleteSeance(seance.getId());
                    if (estSupprime) {
                        Toast.makeText(this, "Séance supprimée !", Toast.LENGTH_SHORT).show();
                        chargerSeancesDuJour();
                    } else {
                        Toast.makeText(this, "Échec de la suppression.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}