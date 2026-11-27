package com.example.tp_4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.airbnb.lottie.LottieAnimationView;

public class WelcomeActivity extends AppCompatActivity {

    private LinearLayout llHeader;
    private LottieAnimationView lottieAnimation;
    private Button btnGetStarted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if user is already logged in -> Redirect directly to Home
        if (UserSession.getUserId(this) > 0) {
            Intent intent = new Intent(WelcomeActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_welcome);

        // Adjust for status bar / window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        llHeader = findViewById(R.id.llHeader);
        lottieAnimation = findViewById(R.id.lottieAnimation);
        btnGetStarted = findViewById(R.id.btnGetStarted);

        // Ensure Lottie animation plays instantly upon inflation
        if (lottieAnimation != null) {
            lottieAnimation.playAnimation();
        }

        // Start enter animations for text and button
        setupEnterAnimations();

        // Button click listener
        if (btnGetStarted != null) {
            btnGetStarted.setOnClickListener(this::handleGetStartedClick);
        }
    }

    private void setupEnterAnimations() {
        // 1. Fade-In & Slide-Down for Top Header
        if (llHeader != null) {
            llHeader.setTranslationY(-50f);
            llHeader.setAlpha(0f);
            llHeader.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(500)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }

        // 2. Slide-Up for the "Let's Get Started" Button
        if (btnGetStarted != null) {
            btnGetStarted.setTranslationY(80f);
            btnGetStarted.setAlpha(0f);
            btnGetStarted.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(500)
                    .setStartDelay(200)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    private void handleGetStartedClick(View view) {
        if (view != null) {
            view.setEnabled(false);
        }

        Intent intent = new Intent(WelcomeActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}