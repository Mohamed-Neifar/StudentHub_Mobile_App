package com.example.tp_4;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.security.SecureRandom;
import java.util.Locale;

public class OtpManager {

    private static final String PREF_NAME = "otp_prefs";
    private static final String KEY_OTP_CODE = "otp_code_";
    private static final String KEY_OTP_EXPIRY = "otp_expiry_";
    private static final String KEY_OTP_ATTEMPTS = "otp_attempts_";
    private static final String KEY_OTP_RESEND_TIME = "otp_resend_time_";

    public static final long OTP_VALIDITY_DURATION_MS = 5 * 60 * 1000; // 5 Minutes
    public static final long RESEND_COOLDOWN_MS = 60 * 1000; // 60 Seconds
    public static final int MAX_VERIFICATION_ATTEMPTS = 5;

    // Set to true for local testing & development, false for production email dispatch
    private static boolean devMode = true;

    private final SharedPreferences prefs;
    private final SecureRandom random = new SecureRandom();

    public OtpManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isDevMode() {
        return devMode;
    }

    public static void setDevMode(boolean isDev) {
        devMode = isDev;
    }

    /**
     * Generates a new 5-digit OTP, invalidates previous codes, and resets attempt counter.
     */
    public String generateAndSendOtp(String email) {
        String emailKey = email.toLowerCase().trim();

        // 1. Generate 5-digit code with leading zero support
        int codeInt = random.nextInt(100000);
        String otpCode = String.format(Locale.US, "%05d", codeInt);

        long now = System.currentTimeMillis();
        long expiryTime = now + OTP_VALIDITY_DURATION_MS;

        // 2. Save new code state & invalidate previous
        prefs.edit()
                .putString(KEY_OTP_CODE + emailKey, otpCode)
                .putLong(KEY_OTP_EXPIRY + emailKey, expiryTime)
                .putInt(KEY_OTP_ATTEMPTS + emailKey, 0)
                .putLong(KEY_OTP_RESEND_TIME + emailKey, now + RESEND_COOLDOWN_MS)
                .apply();

        Log.d("OtpManager", "Generated OTP for " + emailKey + ": " + otpCode + " (DevMode: " + devMode + ")");

        // 3. Email Delivery dispatch
        if (!devMode) {
            sendProductionEmail(email, otpCode);
        }

        return otpCode;
    }

    /**
     * Validates entered OTP code.
     */
    public VerificationResult verifyOtp(String email, String enteredOtp) {
        String emailKey = email.toLowerCase().trim();
        String savedCode = prefs.getString(KEY_OTP_CODE + emailKey, null);
        long expiryTime = prefs.getLong(KEY_OTP_EXPIRY + emailKey, 0);
        int attempts = prefs.getInt(KEY_OTP_ATTEMPTS + emailKey, 0);

        long now = System.currentTimeMillis();

        if (savedCode == null) {
            return new VerificationResult(false, "No verification code found. Please request a new code.");
        }

        if (now > expiryTime) {
            return new VerificationResult(false, "Verification code has expired. Please request a new code.");
        }

        if (attempts >= MAX_VERIFICATION_ATTEMPTS) {
            return new VerificationResult(false, "Too many failed attempts. Please request a new code.");
        }

        // Increment attempt count
        attempts++;
        prefs.edit().putInt(KEY_OTP_ATTEMPTS + emailKey, attempts).apply();

        if (savedCode.equals(enteredOtp.trim())) {
            // Success: clear active OTP
            clearOtp(emailKey);
            return new VerificationResult(true, "Email verified successfully!");
        } else {
            int remaining = MAX_VERIFICATION_ATTEMPTS - attempts;
            if (remaining > 0) {
                return new VerificationResult(false, "Incorrect verification code. " + remaining + " attempts remaining.");
            } else {
                return new VerificationResult(false, "Maximum attempts reached. Please request a new code.");
            }
        }
    }

    public long getRemainingResendCooldownMs(String email) {
        String emailKey = email.toLowerCase().trim();
        long nextResendAllowed = prefs.getLong(KEY_OTP_RESEND_TIME + emailKey, 0);
        long now = System.currentTimeMillis();
        return Math.max(0, nextResendAllowed - now);
    }

    public String getActiveOtpForDev(String email) {
        String emailKey = email.toLowerCase().trim();
        return prefs.getString(KEY_OTP_CODE + emailKey, null);
    }

    public void clearOtp(String email) {
        String emailKey = email.toLowerCase().trim();
        prefs.edit()
                .remove(KEY_OTP_CODE + emailKey)
                .remove(KEY_OTP_EXPIRY + emailKey)
                .remove(KEY_OTP_ATTEMPTS + emailKey)
                .remove(KEY_OTP_RESEND_TIME + emailKey)
                .apply();
    }

    private void sendProductionEmail(String email, String otpCode) {
        // Place production SMTP or API integration logic here
        Log.i("OtpManager", "Production email triggered for " + email);
    }

    public static class VerificationResult {
        public final boolean success;
        public final String message;

        public VerificationResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }
}