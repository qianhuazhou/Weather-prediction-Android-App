package edu.uiuc.cs427app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import androidx.core.text.HtmlCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import edu.uiuc.cs427app.clients.OpenWeatherWeatherClient;
import edu.uiuc.cs427app.clients.OpenWeatherWeatherClientProvider;
import edu.uiuc.cs427app.models.openweather.Weather;
import edu.uiuc.cs427app.service.AuthProvider;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;


/**
 * Activity that displays detailed weather information for a selected location.
 *
 * <p>It retrieves weather data from the OpenWeather API based on latitude and longitude
 * passed through an {@link Intent}, and displays temperature, humidity, pressure,
 * wind speed, and cloud cover using the OpenWeatherWeatherClient.</p>
 */
public class DetailsActivity extends AppCompatActivity implements View.OnClickListener{
    private OpenWeatherWeatherClient openWeatherWeatherClient;
    private FirebaseAuth auth;
    private FirebaseUser currentUser;

    /**
     * Initializes the activity, sets up the weather client, retrieves user info,
     * and populates the weather UI with data fetched from the OpenWeather API.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *                           previously being shut down then this Bundle contains
     *                           the data it most recently supplied. Otherwise, it is null.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        // Enable the Up (back) arrow
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true); // Optional
        }

        auth = AuthProvider.getAuth();
        currentUser = auth.getCurrentUser();

        openWeatherWeatherClient = OpenWeatherWeatherClientProvider.getClient();

        // Process the Intent payload that has opened this Activity and show the information accordingly
        String locationName = getIntent().getStringExtra("locationName");
        String welcome = "Welcome to " + locationName;

        // Initializing the GUI elements
        TextView welcomeMessage = findViewById(R.id.welcomeText);
        TextView timeInfoText = findViewById(R.id.timeInfo);

        TextView descriptionText = findViewById(R.id.descriptionText);
        ImageView weatherIconImageView = findViewById(R.id.weatherIcon);
        TextView temperatureText = findViewById(R.id.temperatureText);
        TextView realFeelText = findViewById(R.id.realFeelText);

        TextView humidityText = findViewById(R.id.humidityText);
        TextView pressureText = findViewById(R.id.pressureText);
        TextView windText = findViewById(R.id.windText);
        TextView cloudCoverText = findViewById(R.id.cloudCoverText);

        welcomeMessage.setText(welcome);

        Double latitude = getIntent().getDoubleExtra("latitude", 0.0);
        Double longitude = getIntent().getDoubleExtra("longitude", 0.0);

        // Get the weather information from a Service that connects to a weather server and show the results
        openWeatherWeatherClient.getWeather(latitude, longitude, "imperial").enqueue(new Callback<>() {
            /**
             * Called when the weather data is successfully retrieved.
             * Updates the UI with the current weather details.
             *
             * @param call     The Retrofit call to the weather endpoint.
             * @param response The response containing the {@link Weather} object.
             */
            @Override
            public void onResponse(@NonNull Call<Weather> call, @NonNull Response<Weather> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Weather weather = response.body();

                    if (weather.getWeathers().isEmpty()) {
                        Toast.makeText(DetailsActivity.this, "No weather found for location: " + locationName, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    //set up time
                    Instant nowUTC = Instant.now();
                    ZonedDateTime utcDateTime = nowUTC.atZone(ZoneOffset.UTC);
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.getDefault());
                    String currentUTCTime = utcDateTime.format(formatter);

                    // Get data from weather service
                    String description = weather.getWeathers().get(0).getDescription();
                    String iconCode = weather.getWeathers().get(0).getIcon(); // e.g., "03d"
                    String iconUrl = "https://openweathermap.org/img/wn/" + iconCode + "@2x.png";
                    Glide.with(DetailsActivity.this)
                            .load(iconUrl)
                            .placeholder(R.drawable.ic_weather_placeholder)
                            .into(weatherIconImageView);

                    int cloudCover = weather.getClouds().getCloudiness();
                    Double temp = weather.getDetails().getTemp();
                    Double feel_temp = weather.getDetails().getFeelsLike();
                    int humidity = weather.getDetails().getHumidity();
                    int pressure = weather.getDetails().getPressure();
                    Double windSpeed = weather.getWind().getSpeed();

                    // Update UI with Temperature,Feels like,Humidity,Humidity,Wind speed,Cloud Cover
                    timeInfoText.setText(currentUTCTime);
                    descriptionText.setText(description);
                    temperatureText.setText(HtmlCompat.fromHtml("Temperature: <b>"+ temp+ "°F</b>", HtmlCompat.FROM_HTML_MODE_LEGACY));
                    realFeelText.setText(HtmlCompat.fromHtml("Feels like: <b>"+feel_temp+"°F</b>", HtmlCompat.FROM_HTML_MODE_LEGACY));
                    humidityText.setText(HtmlCompat.fromHtml("Humidity: <b>"+humidity +"%</b>", HtmlCompat.FROM_HTML_MODE_LEGACY));
                    pressureText.setText(HtmlCompat.fromHtml("Pressure: <b>"+pressure +" hPa</b>", HtmlCompat.FROM_HTML_MODE_LEGACY));
                    windText.setText(HtmlCompat.fromHtml("Wind speed: <b>"+windSpeed+ " mph</b>", HtmlCompat.FROM_HTML_MODE_LEGACY));
                    cloudCoverText.setText(HtmlCompat.fromHtml("Cloud Cover: <b>"+cloudCover+ "%</b>", HtmlCompat.FROM_HTML_MODE_LEGACY));
                    Log.d(this.getClass().getName(), weather.toString());
                } else {
                    Log.d(this.getClass().getName(), "Got HTTP status code: " + response.code() + " with message: " + response.body());
                    Toast.makeText(DetailsActivity.this, response.code() + " error retrieving weather for location: " + locationName + ". Error: " + response.body(), Toast.LENGTH_LONG).show();
                }
            }

            /**
             * Called when the weather data retrieval fails.
             * Shows an error message to the user.
             *
             * @param call The Retrofit call to the weather endpoint.
             * @param t    The cause of the failure.
             */
            @Override
            public void onFailure(@NonNull Call<Weather> call, @NonNull Throwable t) {
                Log.d(this.getClass().getName(), "Got failure: " + t.getMessage());
                Toast.makeText(DetailsActivity.this, "Error retrieving weather for location: " + locationName + ". Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        // Weather Insights Button - passing all weather details to WeatherInsightsActivity
        Button btnWeatherInsights = findViewById(R.id.btnWeatherInsights);
        btnWeatherInsights.setOnClickListener(v -> {
            Intent intent = new Intent(DetailsActivity.this, WeatherInsightsActivity.class);
            // Pass as many details as you have available (from updated UI TextViews)
            intent.putExtra("locationName", getIntent().getStringExtra("locationName"));
            intent.putExtra("timeInfo", timeInfoText.getText().toString());
            intent.putExtra("description", descriptionText.getText().toString());
            intent.putExtra("temperature", temperatureText.getText().toString());
            intent.putExtra("humidity", humidityText.getText().toString());
            intent.putExtra("pressure", pressureText.getText().toString());
            intent.putExtra("wind", windText.getText().toString());
            intent.putExtra("cloudCover", cloudCoverText.getText().toString());
            intent.putExtra("realfeel", realFeelText.getText().toString());
            startActivity(intent);
        });

    }

    /**
     * Handles click events on views in this activity.
     * Currently unused but required by {@link View.OnClickListener}.
     *
     * @param view The clicked view.
     */
    @Override
    public void onClick(View view) {

    }

    /**
     * Handles the up/back navigation when the back arrow in the action bar is clicked.
     *
     * @param item The selected menu item.
     * @return true if the item was handled; false otherwise.
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed(); // Navigate back when the up arrow is pressed
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

