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
 * Activity that handles user registration using Firebase Authentication.
 * <p>
 * Allows users to sign up with an email and password. Input validation is performed
 * on both fields. Upon successful registration, the user is redirected to
 * {@link UserLocationsActivity}. A button is also provided to navigate to the login screen.
 */

public class SignupActivity extends AppCompatActivity {

    private EditText editTextEmail, editTextPassword;
    private Button buttonSignup, buttonLogin;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;

    /**
     * Initializes the signup activity, binds UI elements, and sets up button behavior
     * for registering a new user or navigating to the login screen.
     *
     * @param savedInstanceState If the activity is being re-initialized after being
     *                           previously shut down, this contains the data it most recently supplied.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup); //set content view to relevant layout

        mAuth = AuthProvider.getAuth();

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonSignup = findViewById(R.id.buttonSignup);
        buttonLogin = findViewById(R.id.buttonLogin);
        progressBar = findViewById(R.id.progressBar);

        /* Enable user input within the text fields*/
        buttonSignup.setOnClickListener(view -> {
            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();
            //error handling for mis-inputs
            if (TextUtils.isEmpty(email)) {
                editTextEmail.setError("Email is required!");
                return;
            }

            if (TextUtils.isEmpty(password)) {
                editTextPassword.setError("Password is required!");
                return;
            }
            //password length requirement
            if (password.length() < 6) {
                editTextPassword.setError("Password must be at least 6 characters!");
                return;
            }

            progressBar.setVisibility(View.VISIBLE);
            //firebase user creation with given parameters
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        progressBar.setVisibility(View.GONE);
                        if (task.isSuccessful()) {
                            Toast.makeText(SignupActivity.this, "User registered successfully!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(SignupActivity.this, UserLocationsActivity.class));
                            finish();
                        } else {
                            Toast.makeText(SignupActivity.this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        });
        //navigation to the login screen if incorrectly at the signup screen
        buttonLogin.setOnClickListener(view -> {
            startActivity(new Intent(SignupActivity.this, LoginActivity.class));
            finish();
        });
    }
}