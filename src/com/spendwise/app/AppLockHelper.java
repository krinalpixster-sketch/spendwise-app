package com.spendwise.app;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;

/**
 * Handles Fingerprint / Face / Device PIN App Lock using native Android BiometricPrompt & KeyguardManager.
 */
public class AppLockHelper {

    public static final int REQ_KEYGUARD_UNLOCK = 901;
    private static final String PREF_APP_LOCK = "app_lock_enabled";
    public static boolean isSessionUnlocked = false;

    public interface AuthCallback {
        void onSuccess();
        void onFailure(String message);
    }

    public static boolean isAppLockEnabled(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("spendwise_prefs", Context.MODE_PRIVATE);
        return prefs.getBoolean(PREF_APP_LOCK, false);
    }

    public static void setAppLockEnabled(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences("spendwise_prefs", Context.MODE_PRIVATE);
        prefs.edit().putBoolean(PREF_APP_LOCK, enabled).apply();
        if (enabled) {
            isSessionUnlocked = true;
        }
    }

    public static boolean isDeviceSecure(Context context) {
        KeyguardManager km = (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
        return km != null && km.isDeviceSecure();
    }

    public static void authenticate(Activity activity, AuthCallback callback) {
        if (!isDeviceSecure(activity)) {
            isSessionUnlocked = true;
            callback.onSuccess();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            BiometricPrompt.Builder builder = new BiometricPrompt.Builder(activity)
                    .setTitle("Unlock SpendWise")
                    .setSubtitle("Verify with Fingerprint, Face, or Device PIN");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_WEAK
                                | BiometricManager.Authenticators.DEVICE_CREDENTIAL
                );
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                builder.setDeviceCredentialAllowed(true);
            } else {
                builder.setNegativeButton("Use PIN", activity.getMainExecutor(), (d, w) -> launchKeyguard(activity));
            }

            BiometricPrompt prompt = builder.build();
            CancellationSignal cancelSignal = new CancellationSignal();
            prompt.authenticate(cancelSignal, activity.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                    super.onAuthenticationSucceeded(result);
                    isSessionUnlocked = true;
                    activity.runOnUiThread(callback::onSuccess);
                }

                @Override
                public void onAuthenticationError(int errorCode, CharSequence errString) {
                    super.onAuthenticationError(errorCode, errString);
                    activity.runOnUiThread(() -> callback.onFailure(errString != null ? errString.toString() : "Authentication cancelled"));
                }

                @Override
                public void onAuthenticationFailed() {
                    super.onAuthenticationFailed();
                }
            });
        } else {
            launchKeyguard(activity);
        }
    }

    private static void launchKeyguard(Activity activity) {
        KeyguardManager km = (KeyguardManager) activity.getSystemService(Context.KEYGUARD_SERVICE);
        if (km != null) {
            Intent intent = km.createConfirmDeviceCredentialIntent("Unlock SpendWise", "Enter your device PIN or pattern");
            if (intent != null) {
                activity.startActivityForResult(intent, REQ_KEYGUARD_UNLOCK);
            }
        }
    }
}
