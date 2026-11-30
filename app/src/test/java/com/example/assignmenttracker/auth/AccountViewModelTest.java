package com.example.assignmenttracker.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import androidx.annotation.Nullable;
import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Rule;
import org.junit.Test;

public class AccountViewModelTest {

    @Rule
    public InstantTaskExecutorRule instant = new InstantTaskExecutorRule();

    private final FakeSession session = new FakeSession();

    @Test
    public void reflectsTheSessionAndPicksUpALogIn() {
        AccountViewModel vm = new AccountViewModel(session);
        assertNull(vm.getEmail().getValue());
        session.email = "estudiante@example.com";
        vm.refresh();
        assertEquals("estudiante@example.com", vm.getEmail().getValue());
    }

    @Test
    public void logOutClearsIt() {
        session.email = "estudiante@example.com";
        AccountViewModel vm = new AccountViewModel(session);
        vm.logOut();
        assertNull(session.email);
        assertNull(vm.getEmail().getValue());
    }

    static final class FakeSession implements AccountViewModel.Session {
        @Nullable String email;

        @Nullable
        @Override
        public String email() {
            return email;
        }

        @Override
        public void logOut() {
            email = null;
        }
    }
}
