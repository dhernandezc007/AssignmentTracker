package com.example.assignmenttracker.auth;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

/**
 * Who is logged in, for Home's account button (SEC-0-1: debug builds only, demo account).
 * Emits the email, or null when logged out.
 */
public class AccountViewModel extends ViewModel {

    /** The stored session ({@link AuthSession} in the app). */
    public interface Session {
        @Nullable
        String email();

        void logOut();
    }

    private final Session session;
    private final MutableLiveData<String> email = new MutableLiveData<>();

    public AccountViewModel(@NonNull Session session) {
        this.session = session;
        email.setValue(session.email());
    }

    /** The logged-in email, or null. */
    @NonNull
    public LiveData<String> getEmail() {
        return email;
    }

    /** Re-reads the session (Home resumes after Log In). Emits only on a change. */
    public void refresh() {
        String now = session.email();
        if (now == null ? email.getValue() != null : !now.equals(email.getValue())) email.setValue(now);
    }

    public void logOut() {
        session.logOut();
        refresh();
    }

    @NonNull
    public static ViewModelProvider.Factory factory(@NonNull Context context) {
        Context app = context.getApplicationContext();
        return new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends androidx.lifecycle.ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new AccountViewModel(new AuthSession(app));
            }
        };
    }
}
