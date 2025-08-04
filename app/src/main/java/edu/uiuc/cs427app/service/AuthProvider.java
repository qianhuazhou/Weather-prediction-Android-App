package edu.uiuc.cs427app.service;

import com.google.firebase.auth.FirebaseAuth;

/**
 * Simple provider to allow swapping out FirebaseAuth in tests.
 */
public class AuthProvider {
    private static FirebaseAuth instance = null;

    /** Production code calls this. */
    public static FirebaseAuth getAuth() {
        if (instance == null) {
            instance = FirebaseAuth.getInstance();
        }
        return instance;
    }

    /** Tests can call this to inject a fake. */
    public static void setAuth(FirebaseAuth fakeAuth) {
        instance = fakeAuth;
    }
}
