package com.example.tp_4;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class VerifyEmailActivity extends AppCompatActivity {

    private EditText etOtp1, etOtp2, etOtp3, etOtp4, etOtp5;
    private Button btnVerify;
    private TextView tvResend, tvCountdown, tvDescription, tvDevCode;
    private LinearLayout llDevBanner;
    private FrameLayout btnBack;
    private ImageView ivHourglass;

    private OtpManager otpManager;
    private DatabaseHelper dbHelper;
    private CountDownTimer resendTimer;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_email);

        // Status bar insets handling
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Helpers
        otpManager = new OtpManager(this);
        dbHelper = new DatabaseHelper(this);

        // Find Views
        etOtp1 = findViewById(R.id.etOtp1);
        etOtp2 = findViewById(R.id.etOtp2);
        etOtp3 = findViewById(R.id.etOtp3);
        etOtp4 = findViewById(R.id.etOtp4);
        etOtp5 = findViewById(R.id.etOtp5);
        btnVerify = findViewById(R.id.btnVerify);
        tvResend = findViewById(R.id.tvResend);
        tvCountdown = findViewById(R.id.tvCountdown);
        tvDescription = findViewById(R.id.tvDescription);
        tvDevCode = findViewById(R.id.tvDevCode);
        llDevBanner = findViewById(R.id.llDevBanner);
        btnBack = findViewById(R.id.btnBack);
        ivHourglass = findViewById(R.id.ivHourglass);

        // Retrieve Passed Email
        userEmail = getIntent().getStringExtra("USER_EMAIL");
        if (userEmail == null || userEmail.isEmpty()) {
            Toast.makeText(this, "Error: No email provided.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set email context in UI description
        tvDescription.setText("Please enter the 5-digit verification code sent to " + userEmail + " to proceed securely.");

        // If OTP not yet generated for this email, generate a fresh one
        if (otpManager.getActiveOtpForDev(userEmail) == null) {
            otpManager.generateAndSendOtp(userEmail);
        }

        // Setup Dev Banner if in Dev Mode
        updateDevBanner();

        // Setup OTP Box Auto-Focus behavior
        setupOtpInputListeners();

        // Setup Back Button
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Setup Verify Action
        btnVerify.setOnClickListener(v -> verifyEnteredCode());

        // Setup Resend Action
        tvResend.setOnClickListener(v -> resendVerificationCode());

        // Start Countdown Timer (60s)
        startResendTimer(60000);
    }

    private void updateDevBanner() {
        if (OtpManager.isDevMode()) {
            llDevBanner.setVisibility(View.VISIBLE);
            String activeCode = otpManager.getActiveOtpForDev(userEmail);
            tvDevCode.setText("[DEV TESTING MODE] Verification OTP: " + (activeCode != null ? activeCode : "-----"));
        } else {
            llDevBanner.setVisibility(View.GONE);
        }
    }

    private void setupOtpInputListeners() {
        EditText[] otpBoxes = new EditText[]{etOtp1, etOtp2, etOtp3, etOtp4, etOtp5};

        for (int i = 0; i < otpBoxes.length; i++) {
            final int index = i;

            otpBoxes[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1 && index < otpBoxes.length - 1) {
                        otpBoxes[index + 1].requestFocus();
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });

            otpBoxes[i].setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                    if (otpBoxes[index].getText().length() == 0 && index > 0) {
                        otpBoxes[index - 1].requestFocus();
                        otpBoxes[index - 1].setText("");
                        return true;
                    }
                }
                return false;
            });
        }
    }

    private void verifyEnteredCode() {
        String code = etOtp1.getText().toString().trim() +
                etOtp2.getText().toString().trim() +
                etOtp3.getText().toString().trim() +
                etOtp4.getText().toString().trim() +
                etOtp5.getText().toString().trim();

        if (code.length() < 5) {
            Toast.makeText(this, "Please enter all 5 digits of your verification code.", Toast.LENGTH_SHORT).show();
            return;
        }

        OtpManager.VerificationResult result = otpManager.verifyOtp(userEmail, code);

        if (result.success) {
            // Update SQLite
            dbHelper.updateEmailVerificationStatus(userEmail, true);

            User user = dbHelper.getUserByEmail(userEmail);
            if (user != null) {
                UserSession.saveSession(this, user.getId(), user.getEmail(), user.getPrenom());
            }

            Toast.makeText(this, "Email verified successfully!", Toast.LENGTH_SHORT).show();

            // Fetch user info and open HomeActivity
            Intent intent = new Intent(VerifyEmailActivity.this, HomeActivity.class);
            intent.putExtra("USER_EMAIL", userEmail);
            if (user != null) {
                intent.putExtra("USER_PRENOM", user.getPrenom());
            }
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
            // Clear boxes on failure
            clearOtpBoxes();
        }
    }

    private void resendVerificationCode() {
        long remainingCooldown = otpManager.getRemainingResendCooldownMs(userEmail);

        if (remainingCooldown > 0) {
            Toast.makeText(this, "Please wait before requesting another code.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generate new 5-digit code
        otpManager.generateAndSendOtp(userEmail);
        updateDevBanner();

        Toast.makeText(this, "A new 5-digit code has been generated!", Toast.LENGTH_SHORT).show();

        // Restart timer
        startResendTimer(60000);
        clearOtpBoxes();
    }

    private void startResendTimer(long durationMs) {
        if (resendTimer != null) {
            resendTimer.cancel();
        }

        tvResend.setEnabled(false);
        tvResend.setAlpha(0.5f);

        resendTimer = new CountDownTimer(durationMs, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                tvCountdown.setText(String.format(Locale.US, "Resend code in 00:%02d", seconds));
                if (ivHourglass != null) {
                    ivHourglass.setRotation((60 - seconds) * 6f);
                }
            }

            @Override
            public void onFinish() {
                tvCountdown.setText("Didn't receive the code? You can resend now.");
                tvResend.setEnabled(true);
                tvResend.setAlpha(1.0f);
            }
        }.start();
    }

    private void clearOtpBoxes() {
        etOtp1.setText("");
        etOtp2.setText("");
        etOtp3.setText("");
        etOtp4.setText("");
        etOtp5.setText("");
        etOtp1.requestFocus();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (resendTimer != null) {
            resendTimer.cancel();
        }
    }
}