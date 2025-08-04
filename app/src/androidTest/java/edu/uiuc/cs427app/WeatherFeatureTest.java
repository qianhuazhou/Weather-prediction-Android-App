package edu.uiuc.cs427app;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import static edu.uiuc.cs427app.utils.TestUtils.waitFor;

import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertNotNull;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Intent;

import java.util.Locale;

import edu.uiuc.cs427app.clients.OpenWeatherWeatherClient;
import edu.uiuc.cs427app.clients.OpenWeatherWeatherClientProvider;
import edu.uiuc.cs427app.clients.openweather.OpenWeatherWeatherClientBuilder;
import edu.uiuc.cs427app.models.openweather.Weather;
import edu.uiuc.cs427app.service.AuthProvider;
import retrofit2.Response;

@RunWith(AndroidJUnit4.class)
public class WeatherFeatureTest {

    @Before
    public void setUp() throws Exception {
        // mock auths
        FirebaseAuth fakeAuth = mock(FirebaseAuth.class);
        FirebaseUser fakeUser = mock(FirebaseUser.class);
        when(fakeUser.getUid()).thenReturn(UserIdHelper.getUserId());
        when(fakeAuth.getCurrentUser()).thenReturn(fakeUser);
        AuthProvider.setAuth(fakeAuth);

        // use real OpenWeatherAPI client
        OpenWeatherWeatherClient client = new OpenWeatherWeatherClientBuilder()
                .setApiKey(BuildConfig.OPEN_WEATHER_API_KEY)
                .build();
        OpenWeatherWeatherClientProvider.setClient(client);
    }

    /**
     * This test can fail if the first client call gets a response that does not match the response
     * received in the application.
     */
    @Test
    public void testWeatherDetailsWithRealApiMatchesUi_Chicago() throws Exception {
        // Step 1: Make a synchronous call to the actual OpenWeather API
        double latitude = 41.8781;  // Chicago
        double longitude = -87.6298;

        Response<Weather> response = OpenWeatherWeatherClientProvider.getClient().getWeather(latitude, longitude, "imperial").execute();

        assertNotNull(response.body());
        Weather weather = response.body();

        // Extract expected values
        String description = weather.getWeathers().get(0).getDescription();
        Double temp = weather.getDetails().getTemp();
        Double feelsLike = weather.getDetails().getFeelsLike();
        int humidity = weather.getDetails().getHumidity();
        int pressure = weather.getDetails().getPressure();
        Double windSpeed = weather.getWind().getSpeed();
        int cloudCover = weather.getClouds().getCloudiness();

        // Step 2: Launch DetailsActivity with these coordinates
        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), DetailsActivity.class);
        intent.putExtra("locationName", "Chicago");
        intent.putExtra("latitude", latitude);
        intent.putExtra("longitude", longitude);

        // verify UI elements match mock data
        try (ActivityScenario<DetailsActivity> ignored = ActivityScenario.launch(intent)) {
            // Step 3: Wait for the network call to complete
            onView(isRoot()).perform(waitFor(4000));

            // Step 4: Verify UI matches API values
            String expectedText = "Wind speed: " + windSpeed + " mph";

            onView(withId(R.id.windText))
                    .check(matches(withText(containsString(expectedText))));
            onView(withId(R.id.descriptionText)).check(matches(withText(description)));
            onView(withId(R.id.temperatureText)).check(matches(withText(containsString(temp+ "°F"))));
            onView(withId(R.id.realFeelText)).check(matches(withText(containsString(feelsLike+ "°F"))));;
            onView(withId(R.id.humidityText)).check(matches(withText(containsString(humidity + "%"))));
            onView(withId(R.id.pressureText)).check(matches(withText(containsString(pressure + " hPa"))));
            onView(withId(R.id.cloudCoverText)).check(matches(withText(containsString(cloudCover + "%"))));
        }
    }

    /**
     * This test can fail if the first client call gets a response that does not match the response
     * received in the application.
     */
    @Test
    public void testWeatherDetailsWithRealApiMatchesUi_Champaign() throws Exception {
        // Step 1: Make a synchronous call to the actual OpenWeather API
        double latitude = 40.1164841;  // Champaign
        double longitude = -88.2430932;

        Response<Weather> response = OpenWeatherWeatherClientProvider.getClient().getWeather(latitude, longitude, "imperial").execute();

        assertNotNull(response.body());
        Weather weather = response.body();

        // Extract expected values
        String description = weather.getWeathers().get(0).getDescription();
        Double temp = weather.getDetails().getTemp();
        Double feelsLike = weather.getDetails().getFeelsLike();
        int humidity = weather.getDetails().getHumidity();
        int pressure = weather.getDetails().getPressure();
        Double windSpeed = weather.getWind().getSpeed();
        int cloudCover = weather.getClouds().getCloudiness();

        // Step 2: Launch DetailsActivity with these coordinates
        Intent intent = new Intent(InstrumentationRegistry.getInstrumentation().getTargetContext(), DetailsActivity.class);
        intent.putExtra("locationName", "Champaign");
        intent.putExtra("latitude", latitude);
        intent.putExtra("longitude", longitude);

        // verify UI elements match mock data
        try (ActivityScenario<DetailsActivity> ignored = ActivityScenario.launch(intent)) {
            // Step 3: Wait for the network call to complete
            onView(isRoot()).perform(waitFor(4000));

            // Step 4: Verify UI matches API values
            String expectedText = "Wind speed: " + windSpeed + " mph";

            onView(withId(R.id.windText))
                    .check(matches(withText(containsString(expectedText))));
            onView(withId(R.id.descriptionText)).check(matches(withText(description)));
            onView(withId(R.id.temperatureText)).check(matches(withText(containsString(temp+ "°F"))));
            onView(withId(R.id.realFeelText)).check(matches(withText(containsString(feelsLike+ "°F"))));;
            onView(withId(R.id.humidityText)).check(matches(withText(containsString(humidity + "%"))));
            onView(withId(R.id.pressureText)).check(matches(withText(containsString(pressure + " hPa"))));
            onView(withId(R.id.cloudCoverText)).check(matches(withText(containsString(cloudCover + "%"))));
        }
    }
}

