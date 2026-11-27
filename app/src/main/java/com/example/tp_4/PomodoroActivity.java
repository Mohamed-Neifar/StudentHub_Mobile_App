package com.example.tp_4;

import android.content.Context;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.airbnb.lottie.LottieAnimationView;

import java.util.Locale;

public class PomodoroActivity extends AppCompatActivity {

    private TextView tvTimerDisplay, tvTimerStatus;
    private TextView btnPreset25, btnPreset15, btnPreset5;
    private Button btnStartPomodoro, btnPausePomodoro, btnResetPomodoro;
    private FrameLayout btnBack;
    private LottieAnimationView lottieSandyClock;

    private CountDownTimer countDownTimer;
    private boolean timerRunning = false;
    private long startTimeInMillis = 25 * 60 * 1000L; // Default 25 min
    private long timeLeftInMillis = startTimeInMillis;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pomodoro);

        // Window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvTimerDisplay = findViewById(R.id.tvTimerDisplay);
        tvTimerStatus = findViewById(R.id.tvTimerStatus);

        btnPreset25 = findViewById(R.id.btnPreset25);
        btnPreset15 = findViewById(R.id.btnPreset15);
        btnPreset5 = findViewById(R.id.btnPreset5);

        btnStartPomodoro = findViewById(R.id.btnStartPomodoro);
        btnPausePomodoro = findViewById(R.id.btnPausePomodoro);
        btnResetPomodoro = findViewById(R.id.btnResetPomodoro);

        btnBack = findViewById(R.id.btnBack);
        lottieSandyClock = findViewById(R.id.lottieSandyClock);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Setup Preset Selectors
        btnPreset25.setOnClickListener(v -> selectPreset(25 * 60 * 1000L, btnPreset25, "Session de travail (25 min)"));
        btnPreset15.setOnClickListener(v -> selectPreset(15 * 60 * 1000L, btnPreset15, "Pause longue (15 min)"));
        btnPreset5.setOnClickListener(v -> selectPreset(5 * 60 * 1000L, btnPreset5, "Pause courte (5 min)"));

        // Action Buttons
        btnStartPomodoro.setOnClickListener(v -> startTimer());
        btnPausePomodoro.setOnClickListener(v -> pauseTimer());
        btnResetPomodoro.setOnClickListener(v -> resetTimer());

        updateCountDownText();
    }

    private void selectPreset(long durationMs, TextView selectedView, String statusText) {
        if (timerRunning) {
            Toast.makeText(this, "Veuillez mettre en pause ou réinitialiser le chrono avant de changer la durée.", Toast.LENGTH_SHORT).show();
            return;
        }

        startTimeInMillis = durationMs;
        timeLeftInMillis = durationMs;
        tvTimerStatus.setText(statusText);

        // Update tab styles
        TextView[] presets = new TextView[]{btnPreset25, btnPreset15, btnPreset5};
        for (TextView p : presets) {
            if (p == selectedView) {
                p.setBackgroundResource(R.drawable.bg_tab_active);
                p.setTextColor(ContextCompat.getColor(this, R.color.primary_blue));
            } else {
                p.setBackground(null);
                p.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            }
        }

        updateCountDownText();
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountDownText();
            }

            @Override
            public void onFinish() {
                timerRunning = false;
                if (lottieSandyClock != null) {
                    lottieSandyClock.pauseAnimation();
                }

                btnStartPomodoro.setEnabled(true);
                btnPausePomodoro.setEnabled(false);

                triggerFinishAlarm();
            }
        }.start();

        timerRunning = true;
        if (lottieSandyClock != null) {
            lottieSandyClock.playAnimation();
        }

        btnStartPomodoro.setEnabled(false);
        btnPausePomodoro.setEnabled(true);
    }

    private void pauseTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        timerRunning = false;
        if (lottieSandyClock != null) {
            lottieSandyClock.pauseAnimation();
        }

        btnStartPomodoro.setEnabled(true);
        btnPausePomodoro.setEnabled(false);
    }

    private void resetTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        timerRunning = false;
        timeLeftInMillis = startTimeInMillis;

        if (lottieSandyClock != null) {
            lottieSandyClock.pauseAnimation();
            lottieSandyClock.setFrame(0);
        }

        btnStartPomodoro.setEnabled(true);
        btnPausePomodoro.setEnabled(false);

        updateCountDownText();
    }

    private void updateCountDownText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;

        String timeLeftFormatted = String.format(Locale.US, "%02d:%02d", minutes, seconds);
        tvTimerDisplay.setText(timeLeftFormatted);
    }

    private void triggerFinishAlarm() {
        // 1. Ringtone
        try {
            Uri notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            Ringtone ringtone = RingtoneManager.getRingtone(getApplicationContext(), notificationUri);
            if (ringtone != null) {
                ringtone.play();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 2. Vibration
        try {
            Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(1200, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    vibrator.vibrate(1200);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 3. Dialog / Toast
        new AlertDialog.Builder(this)
                .setTitle("Temps écoulé ! ☕")
                .setMessage("Félicitations ! La session est terminée. C'est l'heure de faire une pause.")
                .setPositiveButton("D'accord", null)
                .show();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (timerRunning && countDownTimer != null) {
            // Keep status state intact or pause on backgrounding
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}