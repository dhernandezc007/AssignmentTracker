package com.example.assignmenttracker.auth;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.assignmenttracker.BuildConfig;
import com.example.assignmenttracker.data.db.AppDatabase;

/**
 * Who is logged in on this device. Stored in {@link AppDatabase#AUTH_PREFS_FILE}, which the
 * backup rules exclude (SEC-0-2), so a session is never restored onto another device.
 * Logging in is optional: the app works the same either way.
 */
public final class AuthSession implements AccountViewModel.Session {

    private static final String KEY_EMAIL = "email";

    private final SharedPreferences prefs;

    public AuthSession(@NonNull Context context) {
        String file = AppDatabase.AUTH_PREFS_FILE.replace(".xml", "");
        this.prefs = context.getApplicationContext().getSharedPreferences(file, Context.MODE_PRIVATE);
    }

    /** The logged-in email, or null. Always null when this build has login turned off. */
    @Nullable
    @Override
    public String email() {
        if (!BuildConfig.AUTH_ENABLED) return null;
        return prefs.getString(KEY_EMAIL, null);
    }

    public boolean isLoggedIn() {
        return email() != null;
    }

    public void logIn(@NonNull String email) {
        prefs.edit().putString(KEY_EMAIL, email).apply();
    }

    @Override
    public void logOut() {
        prefs.edit().remove(KEY_EMAIL).apply();
    }
}
