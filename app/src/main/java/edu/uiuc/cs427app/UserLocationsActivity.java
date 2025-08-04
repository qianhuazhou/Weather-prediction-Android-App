package edu.uiuc.cs427app;

import android.content.Intent;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;

import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Set;

import edu.uiuc.cs427app.models.openweather.Location;
import edu.uiuc.cs427app.service.AuthProvider;

/**
 * Activity that displays the current user's saved locations and allows the user to:
 */
public class UserLocationsActivity extends AppCompatActivity implements View.OnClickListener {

    private FirebaseAuth auth;

    private Switch darkModeSwitch;
    private ConstraintLayout mainLayout;
    private SharedPreferences sharedPreferences;
    private String currentUserEmail;
    private static final String PREFS_NAME = "DarkModePrefs";
    private static final String DARK_MODE_KEY_PREFIX = "darkMode_";
    private FirebaseUser currentUser;
    DatabaseManager dbManager;
    LinearLayout container;

    /**
     * Initializes the activity by checking login status, loading saved locations,
     * setting up UI elements, and applying user preferences (like dark mode).
     *
     * @param savedInstanceState If the activity is being re-initialized after being
     *                           previously shut down, this contains the data it most recently supplied.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase Auth
        auth = AuthProvider.getAuth();

        // Check if the user is already logged in
        currentUser = auth.getCurrentUser();

        dbManager = DatabaseManager.getInstance(this);

        Log.d("Logged In User", currentUser.getUid());
        if (currentUser == null) {
            // If not logged in, redirect to LoginActivity
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Get user email or fallback to uid
        currentUserEmail = currentUser.getEmail();
        if (currentUserEmail == null || currentUserEmail.isEmpty()) {
            currentUserEmail = currentUser.getUid();

        }
        String displayName = currentUserEmail.split("@")[0];
        //Displaying Team 27-User at the top
        TextView titleTextView = findViewById(R.id.textView3);
        titleTextView.setText("Team 27 - " + displayName);

        // Initialize shared preferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Obtain user's current collection of locations
        Set<Location> locationSet = dbManager.getSqLiteUserLocationDao().getByUserId(currentUser.getUid());

        container = findViewById(R.id.container);

        //loop through collection and add each of the user's locations to the display
        for (Location location : locationSet) {
            Log.d("Location Added:", location.getName());
            addLocationItem(location);
        }

        //Button mapping between xml elements and Button class
        Button buttonNew = findViewById(R.id.buttonAddLocation);
        Button buttonLogout = findViewById(R.id.buttonLogout);
        //Enabling click functionality
        buttonNew.setOnClickListener(this);
        buttonLogout.setOnClickListener(this);

        // Get the main layout
        mainLayout = findViewById(R.id.main_layout);

        // Initialize dark mode switch
        darkModeSwitch = findViewById(R.id.darkmode);
        darkModeSwitch.setText("Dark Mode");

        // Get user's saved dark mode preference
        boolean isDarkModeEnabled = sharedPreferences.getBoolean(DARK_MODE_KEY_PREFIX + currentUserEmail, false);

        // Set the initial state of the switch based on saved preference
        darkModeSwitch.setChecked(isDarkModeEnabled);

        // Apply the saved dark mode setting immediately
        applyDarkMode(isDarkModeEnabled);

        // Set up the dark mode switch listener
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Get the current user's name
            String userName = getUserDisplayName();

            // Save the preference
            saveDarkModePreference(isChecked);

            // Apply dark mode
            applyDarkMode(isChecked);

            // Show toast with user information
            Toast.makeText(UserLocationsActivity.this,
                    "Dark mode toggled by: " + userName,
                    Toast.LENGTH_SHORT).show();
        });
    }

    /**
     * Gets the display name of the currently authenticated Firebase user.
     * Falls back to email address if display name is unavailable.
     *
     * @return A string representing the user's display name or email.
     */
    private String getUserDisplayName() {
        //Obtain user information for current client
        FirebaseUser user = auth.getCurrentUser();
        String userName = "";
        //Defer to email if user is not returning as intended
        if (user != null) {
            userName = user.getDisplayName();
            if (userName == null || userName.isEmpty()) {
                userName = user.getEmail();
            }
        }
        return userName;
    }

    /**
     * Saves the user's dark mode preference in shared preferences.
     *
     * @param isDarkModeEnabled True if dark mode is enabled; false otherwise.
     */
    private void saveDarkModePreference(boolean isDarkModeEnabled) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(DARK_MODE_KEY_PREFIX + currentUserEmail, isDarkModeEnabled);
        editor.apply();
    }

    /**
     * Applies dark mode or light mode to the main layout.
     *
     * @param isDarkModeEnabled True to apply dark mode, false for light mode.
     */
    private void applyDarkMode(boolean isDarkModeEnabled) {
        if (isDarkModeEnabled) {
            // Switch to dark mode (grey background)
            mainLayout.setBackgroundColor(Color.GRAY);
        } else {
            // Switch to light mode (white background)
            mainLayout.setBackgroundColor(Color.WHITE);
        }

    }

    /**
     * Handles click events for buttons in the activity.
     * Launches either {@link AddCityActivity} or logs out the user.
     *
     * @param view The clicked view.
     */
    @Override
    public void onClick(View view) {
        /*button click handler. Each of the 3 corresponds to the launching of a different activity*/
        int id = view.getId();
        if (id == R.id.buttonAddLocation) {
            //Begin the location addition activity
            Intent intent = new Intent(this, AddCityActivity.class);
            startActivity(intent);
            Log.d("View Id:", "buttonAddLocation");
        } else {
            auth.signOut(); // Sign out the user
            Log.d("View Id:", "buttonLogout");
            startActivity(new Intent(this, LoginActivity.class));
            finish(); // Close the MainActivity
        }
    }
    /**
     * Dynamically adds a row to the container layout showing a location
     * with action buttons: Show Details, Delete, Show Map.
     *
     * @param location The location object containing name, country, and coordinates.
     */
    private void addLocationItem(Location location) {

        // Create horizontal layout container for the row
        LinearLayout rowLayout = new LinearLayout(this);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        rowLayout.setPadding(0, 16, 0, 16); // Top and bottom padding
        rowLayout.setGravity(Gravity.CENTER_VERTICAL); // Vertically center contents

        // Define margin for buttons
        int marginInPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 4, getResources().getDisplayMetrics());

        // Button layout params with equal weight and horizontal margin
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 2.0f);
        buttonParams.setMargins(marginInPx, 0, marginInPx, 0);

        // Create and configure location label
        TextView locationText = new TextView(this);
        String fullLocationName;
        if (location.getState() != null) {
            fullLocationName = String.format("%s, %s, %s", location.getName(), location.getState(), location.getCountry());
        } else {
            fullLocationName = String.format("%s, %s", location.getName(), location.getCountry());
        }
        locationText.setText(fullLocationName);
        locationText.setTextSize(16);
        locationText.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 2.0f)); // Slightly smaller weight

        // Create button background with purple color and rounded corners
        GradientDrawable buttonBg = new GradientDrawable();
        buttonBg.setColor(ContextCompat.getColor(this, R.color.purple_500));
        buttonBg.setCornerRadius(16);  // Rounded corners

        // Create "SHOW DETAILS" button and adding the Action Listener
        Button showDetailsButton = createStyledButton("Weather", buttonParams, buttonBg);
        showDetailsButton.setOnClickListener(v -> {
            //Toast.makeText(this, "Showing details for " + fullLocationName, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, DetailsActivity.class);
            String locationName = location.getState() != null ?
                    location.getName() + ", " + location.getState() + ", " + location.getCountry() :
                    location.getName() + ", " + location.getCountry();
            intent.putExtra("locationName", locationName);
            intent.putExtra("latitude", location.getLatitude());
            intent.putExtra("longitude", location.getLongitude());
            startActivity(intent);
        });

        // Create "DELETE" button and adding the Action Listener
        Button deleteLocationButton = createStyledButton("Delete", buttonParams, buttonBg);
        deleteLocationButton.setId(R.id.delete_button);
        deleteLocationButton.setOnClickListener(v -> {
            //Toast.makeText(this, "Deleting location for " + fullLocationName, Toast.LENGTH_SHORT).show();
            dbManager.getSqLiteUserLocationDao().delete(currentUser.getUid(), location);
            container.removeView(rowLayout); // Remove the row from the container
        });

        // Create "SHOW MAP" button and adding the Action Listener
        Button showMapButton = createStyledButton("Map", buttonParams, buttonBg);
        showMapButton.setOnClickListener(v -> {
            // Toast.makeText(this, "Opening map for " + fullLocationName, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MapActivity.class);
            intent.putExtra("latitude", location.getLatitude());
            intent.putExtra("longitude", location.getLongitude());
            intent.putExtra("locationName", fullLocationName);
            startActivity(intent);
        });

        // Add all components to the horizontal row layout
        rowLayout.addView(locationText);
        rowLayout.addView(showDetailsButton);
        rowLayout.addView(deleteLocationButton);
        rowLayout.addView(showMapButton);

        // Add the row layout to the parent container
        container.addView(rowLayout);
    }

    /**
     * Creates a styled button with preset colors, padding, and elevation.
     *
     * @param text       The button label text.
     * @param params     Layout parameters for the button.
     * @param background The background drawable for the button.
     * @return A styled {@link Button} ready to be added to the layout.
     */
    private Button createStyledButton(String text, LinearLayout.LayoutParams params, Drawable background) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(true);
        button.setTextColor(Color.WHITE);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);  // Adjust size if needed
        button.setLayoutParams(params);
        button.setBackground(background);

        // Improve padding for better touch target size
        int verticalPadding = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics());
        int horizontalPadding = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics());
        button.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding);

        // Optional elevation for modern look
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            button.setElevation(4);
        }

        return button;
    }

}

