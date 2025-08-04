
 package edu.uiuc.cs427app;

import android.content.Intent;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

import edu.uiuc.cs427app.clients.OpenWeatherLocationClient;
import edu.uiuc.cs427app.clients.OpenWeatherLocationClientProvider;
import edu.uiuc.cs427app.clients.openweather.OpenWeatherLocationClientBuilder;
import edu.uiuc.cs427app.models.openweather.Location;
import edu.uiuc.cs427app.service.AuthProvider;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

 /**
  * Activity that allows a logged-in user to add a city by entering its name.
  * <p>
  * The city name is validated using the OpenWeather API. If a valid city is found,
  * it is stored in the local SQLite database and the user is redirected to the
  * UserLocationsActivity.
  */
 public class AddCityActivity extends AppCompatActivity implements View.OnClickListener {

    private OpenWeatherLocationClient openWeatherLocationClient;
    private EditText userCity;
    private FirebaseAuth auth;
    private FirebaseUser currentUser;

    DatabaseManager dbManager;

     /**
      * Called when the activity is starting. Initializes the UI components,
      * Firebase authentication, and OpenWeather API client.
      */
    @Override
    protected void onStart() {
        super.onStart();
        setContentView(R.layout.city_activity); //display city activity xml

        dbManager = DatabaseManager.getInstance(this);

        // Initialize Firebase Auth
        auth = AuthProvider.getAuth();

        // Check if the user is already logged in
        currentUser = auth.getCurrentUser();

        openWeatherLocationClient = OpenWeatherLocationClientProvider.getClient();

        // Enable the Up (back) arrow
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true); // Optional
        }

        userCity = findViewById(R.id.editTextCityName); //linking of text input field with object
        Button buttonNew = findViewById(R.id.buttonSaveCity); //linking of confirmation button with object
        buttonNew.setOnClickListener(this);

    }

     /**
      * Handles click events on views in this activity.
      * Currently listens for the "Save City" button click to retrieve and save a city.
      *
      * @param view The view that was clicked.
      */
     @Override
     public void onClick(View view) {
         int id = view.getId();
         if (id == R.id.buttonSaveCity) {
             String cityName = userCity.getText() != null ? userCity.getText().toString().trim() : "";
             if (cityName.isEmpty()) {
                 Toast.makeText(this, "Please Enter Valid City",  Toast.LENGTH_LONG).show();
                 return;
             }

             openWeatherLocationClient
                     .getLocations(cityName, 1)
                     .enqueue(new Callback<List<Location>>() {
                         /**
                          * Called when a response is received from the OpenWeather API.
                          * If a valid city is found, inserts it into the local database and
                          * navigates to the {@link UserLocationsActivity}.
                          *
                          * @param call     The Retrofit call object.
                          * @param response The response received.
                          */
                         @Override
                         public void onResponse(@NonNull Call<List<Location>> call,
                                                @NonNull Response<List<Location>> response) {
                             if (!response.isSuccessful() || response.body() == null) {
                                 Toast.makeText(AddCityActivity.this,  "Error fetching location: " + response.code(),  Toast.LENGTH_LONG).show();
                                 return;
                             }
                             List<Location> locations = response.body();
                             if (locations.isEmpty()) {
                                 Toast.makeText(AddCityActivity.this,  "No such location found!", Toast.LENGTH_SHORT).show();
                                 return;
                             }
                             dbManager.getSqLiteUserLocationDao()
                                     .insert(currentUser.getUid(), locations.get(0));
                             startActivity(new Intent(AddCityActivity.this,
                                     UserLocationsActivity.class));
                         }

                         /**
                          * Called when the API request fails.
                          *
                          * @param call The Retrofit call object.
                          * @param t    The throwable describing the error.
                          */
                         @Override
                         public void onFailure(@NonNull Call<List<Location>> call,
                                               @NonNull Throwable t) {
                             Log.e(getClass().getSimpleName(), "API failure", t);
                             Toast.makeText(AddCityActivity.this, "Error retrieving locations: " + t.getMessage(), Toast.LENGTH_LONG).show();
                         }
                     });
         }

     }

     /**
      * Handles action bar item selections, including back navigation.
      *
      * @param item The selected menu item.
      * @return true if the up (back) button was handled; false otherwise.
      */
     @Override
     public boolean onOptionsItemSelected(@NonNull MenuItem item) {
         if (item.getItemId() == android.R.id.home) {
             onBackPressed(); // Finish the activity and return to the previous screen.
             return true;
         }
         return super.onOptionsItemSelected(item);
     }

}


