package com.example.tp_4;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private TextView tvWelcomeHome, tvStatTasks, tvStatDeadlines;
    private TextView tvEmptyMatieresHome, tvEmptyTasksHome;
    private LinearLayout llMatieresContainer, llTasksContainer;
    private LinearLayout btnLogoutHome;
    private Button btnNavMatieres, btnNavTaches, btnNavEmploiDuTemps, btnNavPomodoro;
    private BottomNavigationView bottomNavigation;

    private DatabaseHelper dbHelper;
    private String userEmail;
    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Adjust for status bar / window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        // Initialize Views
        tvWelcomeHome = findViewById(R.id.tvWelcomeHome);
        tvStatTasks = findViewById(R.id.tvStatTasks);
        tvStatDeadlines = findViewById(R.id.tvStatDeadlines);
        tvEmptyMatieresHome = findViewById(R.id.tvEmptyMatieresHome);
        tvEmptyTasksHome = findViewById(R.id.tvEmptyTasksHome);
        llMatieresContainer = findViewById(R.id.llMatieresContainer);
        llTasksContainer = findViewById(R.id.llTasksContainer);

        btnLogoutHome = findViewById(R.id.btnLogoutHome);
        btnNavMatieres = findViewById(R.id.btnNavMatieres);
        btnNavTaches = findViewById(R.id.btnNavTaches);
        btnNavEmploiDuTemps = findViewById(R.id.btnNavEmploiDuTemps);
        btnNavPomodoro = findViewById(R.id.btnNavPomodoro);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Retrieve user session info
        userId = UserSession.getUserId(this);
        userEmail = UserSession.getUserEmail(this);
        String prenom = UserSession.getUserPrenom(this);

        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = getIntent().getStringExtra("USER_EMAIL");
        }
        if (prenom == null || prenom.isEmpty()) {
            prenom = getIntent().getStringExtra("USER_PRENOM");
        }

        if (userId <= 0 && userEmail != null) {
            userId = dbHelper.getUserIdByEmail(userEmail);
        }

        // Format welcome text using string resources
        if (prenom != null && !prenom.isEmpty()) {
            tvWelcomeHome.setText(getString(R.string.welcome_format, prenom));
        } else if (userEmail != null && !userEmail.isEmpty()) {
            String nameFromEmail = userEmail.contains("@") ? userEmail.split("@")[0] : userEmail;
            tvWelcomeHome.setText(getString(R.string.welcome_format, nameFromEmail));
        } else {
            tvWelcomeHome.setText(getString(R.string.welcome_default));
        }

        // Logout listener
        if (btnLogoutHome != null) {
            btnLogoutHome.setOnClickListener(v -> {
                UserSession.clearSession(this);
                Toast.makeText(this, getString(R.string.logout_success), Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            });
        }

        // Bottom Navigation View listener
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    return true;
                } else if (itemId == R.id.nav_matieres) {
                    Intent intent = new Intent(HomeActivity.this, MatiereListActivity.class);
                    if (userEmail != null) intent.putExtra("USER_EMAIL", userEmail);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_tasks) {
                    Intent intent = new Intent(HomeActivity.this, TaskListActivity.class);
                    if (userEmail != null) intent.putExtra("USER_EMAIL", userEmail);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
                    if (userEmail != null) intent.putExtra("USER_EMAIL", userEmail);
                    startActivity(intent);
                    return true;
                }
                return false;
            });
        }

        // Navigation Quick Action listeners
        if (btnNavMatieres != null) {
            btnNavMatieres.setOnClickListener(v -> {
                if (bottomNavigation != null) {
                    bottomNavigation.setSelectedItemId(R.id.nav_matieres);
                } else {
                    Intent intent = new Intent(HomeActivity.this, MatiereListActivity.class);
                    if (userEmail != null) intent.putExtra("USER_EMAIL", userEmail);
                    startActivity(intent);
                }
            });
        }

        if (btnNavTaches != null) {
            btnNavTaches.setOnClickListener(v -> {
                if (bottomNavigation != null) {
                    bottomNavigation.setSelectedItemId(R.id.nav_tasks);
                } else {
                    Intent intent = new Intent(HomeActivity.this, TaskListActivity.class);
                    if (userEmail != null) intent.putExtra("USER_EMAIL", userEmail);
                    startActivity(intent);
                }
            });
        }

        if (btnNavEmploiDuTemps != null) {
            btnNavEmploiDuTemps.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, EmploiDuTempsActivity.class);
                if (userEmail != null) intent.putExtra("USER_EMAIL", userEmail);
                startActivity(intent);
            });
        }

        if (btnNavPomodoro != null) {
            btnNavPomodoro.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, PomodoroActivity.class);
                if (userEmail != null) intent.putExtra("USER_EMAIL", userEmail);
                startActivity(intent);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
        refreshDashboardData();
    }

    private void refreshDashboardData() {
        userId = UserSession.getUserId(this);
        if (userId <= 0 && userEmail != null) {
            userId = dbHelper.getUserIdByEmail(userEmail);
        }
        if (userId <= 0) {
            userId = 1; // Fallback for dev testing
        }

        // 1. Stats
        int taskCount = dbHelper.getTaskCount(userId);
        int deadlineCount = dbHelper.getDeadlineCount(userId);

        if (tvStatTasks != null) tvStatTasks.setText(String.valueOf(taskCount));
        if (tvStatDeadlines != null) tvStatDeadlines.setText(String.valueOf(deadlineCount));

        // 2. Matières Preview
        if (llMatieresContainer != null) {
            List<Matiere> topMatieres = dbHelper.getTopMatieres(userId, 3);
            llMatieresContainer.removeAllViews();

            if (topMatieres.isEmpty()) {
                if (tvEmptyMatieresHome != null) tvEmptyMatieresHome.setVisibility(View.VISIBLE);
                llMatieresContainer.setVisibility(View.GONE);
            } else {
                if (tvEmptyMatieresHome != null) tvEmptyMatieresHome.setVisibility(View.GONE);
                llMatieresContainer.setVisibility(View.VISIBLE);

                for (int i = 0; i < topMatieres.size(); i++) {
                    Matiere m = topMatieres.get(i);
                    View itemView = getLayoutInflater().inflate(R.layout.item_matiere_preview, llMatieresContainer, false);

                    View viewColorBadge = itemView.findViewById(R.id.viewColorBadge);
                    TextView tvNom = itemView.findViewById(R.id.tvNomMatiere);
                    TextView tvCode = itemView.findViewById(R.id.tvCodeMatiere);

                    tvNom.setText(m.getNom());

                    if (m.getCode() != null && !m.getCode().isEmpty()) {
                        tvCode.setVisibility(View.VISIBLE);
                        tvCode.setText(m.getCode());
                    } else {
                        tvCode.setVisibility(View.GONE);
                    }

                    if (m.getCouleur() != null && !m.getCouleur().isEmpty()) {
                        try {
                            viewColorBadge.getBackground().setTint(Color.parseColor(m.getCouleur()));
                        } catch (Exception ignored) {
                            viewColorBadge.getBackground().setTint(Color.parseColor("#0066FF"));
                        }
                    }

                    llMatieresContainer.addView(itemView);

                    if (i < topMatieres.size() - 1) {
                        View divider = new View(this);
                        divider.setLayoutParams(new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, 1));
                        divider.setBackgroundColor(Color.parseColor("#E5E7EB"));
                        llMatieresContainer.addView(divider);
                    }
                }
            }
        }

        // 3. Tâches Preview
        if (llTasksContainer != null) {
            List<Tache> recentTasks = dbHelper.getRecentTasks(userId, 3);
            llTasksContainer.removeAllViews();

            if (recentTasks.isEmpty()) {
                if (tvEmptyTasksHome != null) tvEmptyTasksHome.setVisibility(View.VISIBLE);
                llTasksContainer.setVisibility(View.GONE);
            } else {
                if (tvEmptyTasksHome != null) tvEmptyTasksHome.setVisibility(View.GONE);
                llTasksContainer.setVisibility(View.VISIBLE);

                for (int i = 0; i < recentTasks.size(); i++) {
                    Tache t = recentTasks.get(i);
                    View itemView = getLayoutInflater().inflate(R.layout.item_task_preview, llTasksContainer, false);

                    TextView tvTitre = itemView.findViewById(R.id.tvTitreTask);
                    TextView tvStatus = itemView.findViewById(R.id.tvStatusTask);

                    tvTitre.setText(t.getTitre());

                    boolean isCompleted = (t.getStatut() == 1);
                    if (isCompleted) {
                        tvTitre.setPaintFlags(tvTitre.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                        tvTitre.setAlpha(0.6f);
                        tvStatus.setText("Terminé");
                        tvStatus.setBackgroundResource(R.drawable.bg_tag_completed);
                        tvStatus.setTextColor(Color.parseColor("#059669"));
                    } else {
                        tvTitre.setPaintFlags(tvTitre.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                        tvTitre.setAlpha(1.0f);
                        tvStatus.setText("En cours");
                        tvStatus.setBackgroundResource(R.drawable.bg_tag_in_progress);
                        tvStatus.setTextColor(Color.parseColor("#1D4ED8"));
                    }

                    llTasksContainer.addView(itemView);

                    if (i < recentTasks.size() - 1) {
                        View divider = new View(this);
                        divider.setLayoutParams(new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, 1));
                        divider.setBackgroundColor(Color.parseColor("#E5E7EB"));
                        llTasksContainer.addView(divider);
                    }
                }
            }
        }
    }
}