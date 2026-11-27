package com.example.tp_4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private FrameLayout btnBack;
    private DatabaseHelper dbHelper;
    private OtpManager otpManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Adjust for status bar / window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialisation du helper SQLite et OtpManager
        dbHelper = new DatabaseHelper(this);
        otpManager = new OtpManager(this);

        // Force SQLite to open an active connection immediately on launch
        dbHelper.getReadableDatabase();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        btnBack = findViewById(R.id.btnBack);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (isTaskRoot()) {
                    Intent intent = new Intent(LoginActivity.this, WelcomeActivity.class);
                    startActivity(intent);
                }
                finish();
            });
        }

        // Lien vers la création de compte (Tab / Link)
        if (tvRegister != null) {
            tvRegister.setOnClickListener(v -> {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            });
        }

        // Connexion basée sur la base de données SQLite
        btnLogin.setOnClickListener(v -> connecterUtilisateur());
    }

    private void connecterUtilisateur() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // 1. Vérifier que les champs ne sont pas vides
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez saisir votre e-mail et votre mot de passe.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Recherche de l'utilisateur dans la base de données SQLite
        User user = dbHelper.getUserByEmail(email);

        if (user == null) {
            // Aucun compte ne correspond à cet e-mail -> Proposer de créer un compte
            Toast.makeText(this, "Aucun compte trouvé avec cet e-mail. Veuillez créer un compte.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        } else {
            // L'utilisateur existe, on vérifie son mot de passe
            if (user.getPassword().equals(password)) {
                // Check if email is verified
                if (!user.isEmailVerified()) {
                    Toast.makeText(this, "Please verify your email address before logging in.", Toast.LENGTH_LONG).show();
                    otpManager.generateAndSendOtp(user.getEmail());

                    Intent intent = new Intent(LoginActivity.this, VerifyEmailActivity.class);
                    intent.putExtra("USER_EMAIL", user.getEmail());
                    startActivity(intent);
                    return;
                }

                // Save session in SharedPreferences
                UserSession.saveSession(this, user.getId(), user.getEmail(), user.getPrenom());

                // Informations correctes et e-mail vérifié -> Ouvrir l'espace personnel
                Toast.makeText(this, "Connexion réussie !", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                intent.putExtra("USER_EMAIL", user.getEmail());
                intent.putExtra("USER_PRENOM", user.getPrenom());
                startActivity(intent);
                finish(); // Empêche de revenir en arrière vers LoginActivity
            } else {
                // Mot de passe incorrect
                Toast.makeText(this, "Mot de passe incorrect. Veuillez réessayer.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}