package com.example.assignmenttracker.auth;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** SEC-0-1 placeholder: the hard-coded demo account check. */
public class DemoAccountTest {

    private static final String EMAIL = "estudiante@example.com";
    private static final String PASSWORD = "milpa123";

    @Test
    public void theDemoAccountMatches() {
        assertTrue(DemoAccount.matches(EMAIL, PASSWORD, EMAIL, PASSWORD));
    }

    @Test
    public void emailIsTrimmedAndCaseInsensitive() {
        assertTrue(DemoAccount.matches("  Estudiante@Example.COM ", PASSWORD, EMAIL, PASSWORD));
    }

    @Test
    public void passwordIsExact() {
        assertFalse(DemoAccount.matches(EMAIL, "Milpa123", EMAIL, PASSWORD));
        assertFalse(DemoAccount.matches(EMAIL, "milpa123 ", EMAIL, PASSWORD));
        assertFalse(DemoAccount.matches(EMAIL, "", EMAIL, PASSWORD));
    }

    @Test
    public void wrongEmailFails() {
        assertFalse(DemoAccount.matches("otro@example.com", PASSWORD, EMAIL, PASSWORD));
        assertFalse(DemoAccount.matches(null, PASSWORD, EMAIL, PASSWORD));
    }

    /** A release build has no demo account (empty values): nothing, not even empty input, logs in. */
    @Test
    public void noDemoAccountMeansNoLogin() {
        assertFalse(DemoAccount.matches("", "", "", ""));
        assertFalse(DemoAccount.matches(EMAIL, PASSWORD, "", ""));
    }
}
