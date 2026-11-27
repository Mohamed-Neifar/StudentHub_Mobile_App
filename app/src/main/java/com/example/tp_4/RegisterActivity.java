package com.example.tp_4;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNom, etPrenom, etEmailRegister, etPasswordRegister, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLogin;
    private FrameLayout btnBack;
    private DatabaseHelper dbHelper;
    private OtpManager otpManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Adjust for status bar / window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialisation de SQLite DatabaseHelper & OtpManager
        dbHelper = new DatabaseHelper(this);
        otpManager = new OtpManager(this);

        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etEmailRegister = findViewById(R.id.etEmailRegister);
        etPasswordRegister = findViewById(R.id.etPasswordRegister);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
        btnBack = findViewById(R.id.btnBack);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Lien pour revenir à la connexion
        if (tvLogin != null) {
            tvLogin.setOnClickListener(v -> finish());
        }

        // Action lors du clic sur "Register"
        btnRegister.setOnClickListener(v -> inscrireUtilisateurSQLite());
    }

    private void inscrireUtilisateurSQLite() {
        // 1. Récupération des informations du formulaire
        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String email = etEmailRegister.getText().toString().trim();
        String password = etPasswordRegister.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // 2. Effectuer les validations nécessaires
        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email format!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match!", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Vérifier l'unicité de l'e-mail dans SQLite
        if (dbHelper.checkEmailExists(email)) {
            Toast.makeText(this, "This email is already associated with an account!", Toast.LENGTH_SHORT).show();
            return;
        }

        // 4. Insérer l'utilisateur dans SQLite avec is_email_verified = false
        User nouveauUser = new User(nom, prenom, email, password, false);
        boolean estInsere = dbHelper.insertUser(nouveauUser);

        // 5. Générer l'OTP et rediriger vers VerifyEmailActivity
        if (estInsere) {
            otpManager.generateAndSendOtp(email);
            Toast.makeText(this, "Account created! A verification code has been generated.", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(RegisterActivity.this, VerifyEmailActivity.class);
            intent.putExtra("USER_EMAIL", email);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}