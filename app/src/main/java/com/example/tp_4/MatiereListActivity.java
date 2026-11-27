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

import java.util.ArrayList;
import java.util.List;

public class MatiereListActivity extends AppCompatActivity implements MatiereAdapter.OnMatiereActionListener {

    private RecyclerView rvMatieres;
    private TextView tvEmptyMatieres;
    private FloatingActionButton fabAddMatiere;
    private FrameLayout btnBack;

    private DatabaseHelper dbHelper;
    private MatiereAdapter adapter;
    private List<Matiere> matiereList = new ArrayList<>();
    private String userEmail;
    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_matiere_list);

        // Window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        rvMatieres = findViewById(R.id.rvMatieres);
        tvEmptyMatieres = findViewById(R.id.tvEmptyMatieres);
        fabAddMatiere = findViewById(R.id.fabAddMatiere);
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

        // Setup RecyclerView
        rvMatieres.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MatiereAdapter(matiereList, this);
        rvMatieres.setAdapter(adapter);

        // FAB Click -> Open AddMatiereActivity
        fabAddMatiere.setOnClickListener(v -> {
            Intent intent = new Intent(MatiereListActivity.this, AddMatiereActivity.class);
            if (userEmail != null) {
                intent.putExtra("USER_EMAIL", userEmail);
            }
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerMatieres();
    }

    private void chargerMatieres() {
        userId = UserSession.getUserId(this);
        if (userId <= 0 && userEmail != null) {
            userId = dbHelper.getUserIdByEmail(userEmail);
        }

        if (userId > 0) {
            matiereList = dbHelper.getAllMatieres(userId);
        } else {
            matiereList = new ArrayList<>();
        }

        if (matiereList.isEmpty()) {
            tvEmptyMatieres.setVisibility(View.VISIBLE);
            rvMatieres.setVisibility(View.GONE);
        } else {
            tvEmptyMatieres.setVisibility(View.GONE);
            rvMatieres.setVisibility(View.VISIBLE);
            adapter.setMatiereList(matiereList);
        }
    }

    @Override
    public void onItemClick(Matiere matiere) {
        Intent intent = new Intent(MatiereListActivity.this, AddMatiereActivity.class);
        intent.putExtra("MATIERE_ID", matiere.getId());
        if (userEmail != null) {
            intent.putExtra("USER_EMAIL", userEmail);
        }
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Matiere matiere) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la matière")
                .setMessage("Voulez-vous vraiment supprimer la matière \"" + matiere.getNom() + "\" ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    boolean estSupprime = dbHelper.deleteMatiere(matiere.getId());
                    if (estSupprime) {
                        Toast.makeText(this, "Matière supprimée !", Toast.LENGTH_SHORT).show();
                        chargerMatieres();
                    } else {
                        Toast.makeText(this, "Échec de la suppression.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}