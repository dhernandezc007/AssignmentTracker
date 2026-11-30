package com.example.assignmenttracker.auth;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.assignmenttracker.BuildConfig;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

/**
 * SECURITY: placeholder, not authentication. See SEC-0-1.
 *
 * <p>One hard-coded account, set in the debug build only (build.gradle.kts DEMO_EMAIL and
 * DEMO_PASSWORD). Anyone with the debug APK can read it, so it proves the flow and nothing
 * more. Replace with real sign-in (for example Firebase Authentication) before release.
 */
public final class DemoAccount {

    private DemoAccount() {
    }

    /** The demo email, or "" when this build has no demo account (release). */
    @NonNull
    public static String email() {
        return BuildConfig.DEMO_EMAIL;
    }

    /** The demo password, or "" in release. Debug only: shown as a hint on Log In. */
    @NonNull
    public static String password() {
        return BuildConfig.DEMO_PASSWORD;
    }

    public static boolean isAvailable() {
        return BuildConfig.AUTH_ENABLED && !email().isEmpty() && !password().isEmpty();
    }

    /** Whether the typed email and password are this build's demo account. */
    public static boolean matches(@Nullable String email, @Nullable String password) {
        return isAvailable() && matches(email, password, email(), password());
    }

    /**
     * Pure check: email trimmed and case-insensitive, password exact. An empty expected account
     * never matches, so a release build can't be logged into with empty fields.
     */
    static boolean matches(@Nullable String email, @Nullable String password,
                           @NonNull String expectedEmail, @NonNull String expectedPassword) {
        if (expectedEmail.isEmpty() || expectedPassword.isEmpty()) return false;
        if (email == null || password == null) return false;
        boolean emailOk = email.trim().toLowerCase(Locale.ROOT).equals(expectedEmail.toLowerCase(Locale.ROOT));
        // Constant-time, so a typo's position doesn't show in timing (habit for the real thing).
        boolean passwordOk = MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8),
                expectedPassword.getBytes(StandardCharsets.UTF_8));
        return emailOk & passwordOk;
    }
}
