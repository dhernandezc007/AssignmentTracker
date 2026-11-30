package com.example.assignmenttracker;


import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.example.assignmenttracker.auth.AuthSession;
import com.example.assignmenttracker.auth.DemoAccount;
import com.example.assignmenttracker.databinding.ActivityLoginBinding;

/**
 * Optional Log In, opened from the account button on Home (debug builds only for now).
 * On success it saves the session and goes back to Home; the app works the same logged out.
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;

    @NonNull
    public static Intent newIntent(@NonNull Context context) {
        return new Intent(context, LoginActivity.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // SECURITY: placeholder, not authentication. See SEC-0-1.
        // Checks one hard-coded demo account (debug builds only); release builds refuse to open it.
        if (!BuildConfig.AUTH_ENABLED) {
            finish();
            return;
        }
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        SystemBarInsets.apply(binding.getRoot());

        if (DemoAccount.isAvailable()) {
            binding.tvDemoHint.setText(getString(R.string.login_demo_hint, DemoAccount.email(), DemoAccount.password()));
            binding.tvDemoHint.setVisibility(View.VISIBLE);
        }

        binding.btnLogin.setOnClickListener(v -> attemptLogin());

        binding.tvSignUp.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));

        binding.tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(this, R.string.toast_password_reset_soon, Toast.LENGTH_SHORT).show());
    }

    private void attemptLogin() {
        String email = binding.etEmail.getText() == null ? "" : binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText() == null ? "" : binding.etPassword.getText().toString();

        // Clear old errors
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        boolean valid = true;

        if (email.isEmpty()) {
            binding.tilEmail.setError(getString(R.string.error_email_required));
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError(getString(R.string.error_email_invalid));
            valid = false;
        }

        if (password.isEmpty()) {
            binding.tilPassword.setError(getString(R.string.error_password_required));
            valid = false;
        } else if (password.length() < 6) {
            binding.tilPassword.setError(getString(R.string.error_password_too_short));
            valid = false;
        }

        if (!valid) return;

        performLogin(email, password);
    }

    private void performLogin(@NonNull String email, @NonNull String password) {
        // SECURITY: placeholder, not authentication. See SEC-0-1.
        // TODO: replace with real authentication (Firebase Auth, your API, etc.)
        if (!DemoAccount.matches(email, password)) {
            // One message for both fields, so it doesn't reveal which part was wrong.
            binding.tilPassword.setError(getString(R.string.login_error_wrong));
            binding.etPassword.setText(null);
            binding.etPassword.requestFocus();
            return;
        }
        new AuthSession(this).logIn(DemoAccount.email());
        setResult(RESULT_OK);
        finish(); // back to Home, which shows the account as logged in
    }
}
