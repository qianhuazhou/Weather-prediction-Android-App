package edu.uiuc.cs427app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

import edu.uiuc.cs427app.service.AuthProvider;

/**
 * Activity that handles user login functionality using Firebase Authentication.
 * <p>
 * Provides input fields for email and password, along with navigation to a signup screen.
 * On successful login, the user is redirected to {@link UserLocationsActivity}.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private Button loginButton, signupRedirectButton;
    private ProgressBar progressBar;
    private FirebaseAuth auth;

    /**
     * Initializes the login activity, binds UI components, sets up Firebase authentication,
     * and defines button click behaviors for login and navigation to signup.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *                           previously being shut down then this Bundle contains
     *                           the data it most recently supplied. Otherwise, it is null.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = AuthProvider.getAuth();
        // Initialize the database when the application starts
        DatabaseManager dbManager = DatabaseManager.getInstance(this);

        //linking of xml elements and relevant objects
        emailInput = findViewById(R.id.email);
        passwordInput = findViewById(R.id.password);
        loginButton = findViewById(R.id.loginButton);
        signupRedirectButton = findViewById(R.id.signupRedirect);
        progressBar = findViewById(R.id.progressBar);
        //Enabling clicking of login button
        loginButton.setOnClickListener(view -> loginUser());
        //navigation to signing up if user incorrectly is on the login page
        signupRedirectButton.setOnClickListener(view -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
        });
    }

    /**
     * Attempts to sign the user in with the provided email and password using Firebase Authentication.
     * If fields are empty, shows a warning toast. If login is successful, navigates to
     * {@link UserLocationsActivity}; otherwise, displays an error message.
     */
    private void loginUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        //User popup indicating empty field(s)
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(LoginActivity.this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        //sign-in via firebase using provided credentials
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        //notify user of login success and proceed to main activity
                       // Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, UserLocationsActivity.class));
                        finish();
                    } else {
                        //notify user of error in logging in
                        Toast.makeText(LoginActivity.this, "Login Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}