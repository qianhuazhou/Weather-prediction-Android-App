package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import static edu.uiuc.cs427app.utils.TestUtils.waitFor;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

import edu.uiuc.cs427app.clients.OpenWeatherWeatherClient;
import edu.uiuc.cs427app.clients.OpenWeatherWeatherClientProvider;
import edu.uiuc.cs427app.clients.openweather.OpenWeatherWeatherClientBuilder;
import edu.uiuc.cs427app.service.AuthProvider;
import edu.uiuc.cs427app.utils.TestUtils;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;

@RunWith(AndroidJUnit4.class)
public class MockDetailsActivityTest {
    private MockWebServer mockWeatherServer;
    String testApiKey = "test-api-key";
    String expectedUnits = "imperial";
    private final String mockSuccessWeatherResponse = """
            {
              "coord": {
                "lon": -77.0272,
                "lat": 38.987
              },
              "weather": [
                {
                  "id": 804,
                  "main": "Clouds",
                  "description": "overcast clouds",
                  "icon": "04d"
                }
              ],
              "base": "stations",
              "main": {
                "temp": 71.96,
                "feels_like": 72.81,
                "temp_min": 69.37,
                "temp_max": 74.28,
                "pressure": 1011,
                "humidity": 84,
                "sea_level": 1011,
                "grnd_level": 1002
              },
              "visibility": 10000,
              "wind": {
                "speed": 10.36,
                "deg": 210
              },
              "clouds": {
                "all": 95
              },
              "dt": 1745689318,
              "sys": {
                "type": 2,
                "id": 2002779,
                "country": "US",
                "sunrise": 1745662554,
                "sunset": 1745711731
              },
              "timezone": -14400,
              "id": 4369596,
              "name": "Silver Spring",
              "cod": 200
            }
    """.trim();

    @Before
    public void setUp() throws IOException {
        // mock auths
        FirebaseAuth mockAuth = mock(FirebaseAuth.class);
        FirebaseUser mockUser = mock(FirebaseUser.class);
        when(mockUser.getUid()).thenReturn(UserIdHelper.getUserId());
        when(mockAuth.getCurrentUser()).thenReturn(mockUser);

        AuthProvider.setAuth(mockAuth);

        // mock OpenWeather API server
        mockWeatherServer = new MockWebServer();
        mockWeatherServer.start();

        // real retrofit client
        OpenWeatherWeatherClient weatherClient = new OpenWeatherWeatherClientBuilder()
                .setApiKey(testApiKey)
                .setBaseUrl(mockWeatherServer.url("/").uri().toString())
                .build();

        OpenWeatherWeatherClientProvider.setClient(weatherClient);
    }

    @After
    public void tearDown() throws IOException {
        mockWeatherServer.shutdown();
    }

    @Test
    public void testMockLocationSuccess() {
        // mock web server response
        mockWeatherServer.enqueue(new MockResponse().setResponseCode(200).setBody(mockSuccessWeatherResponse));

        Double expectedLatitude = 25.0;
        Double expectedLongitude = 40.0;

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), DetailsActivity.class);
        intent.putExtra("locationName", "Silver Spring, MD, US");
        intent.putExtra("latitude", expectedLatitude);
        intent.putExtra("longitude", expectedLongitude);

        // verify UI elements match mock data
        try (ActivityScenario<DetailsActivity> ignored = ActivityScenario.launch(intent)) {
            // wait just for video
            onView(isRoot()).perform(waitFor(1000));

            onView(ViewMatchers.withId(R.id.welcomeText)).check(matches(withText("Welcome to Silver Spring, MD, US")));
            onView(ViewMatchers.withId(R.id.descriptionText)).check(matches(withText("overcast clouds")));
            onView(ViewMatchers.withId(R.id.temperatureText)).check(matches(withSubstring("71.96°F")));
            onView(ViewMatchers.withId(R.id.realFeelText)).check(matches(withSubstring("72.81°F")));
            onView(ViewMatchers.withId(R.id.humidityText)).check(matches(withSubstring("84%")));
            onView(ViewMatchers.withId(R.id.pressureText)).check(matches(withSubstring("1011 hPa")));
            onView(ViewMatchers.withId(R.id.windText)).check(matches(withSubstring("10.36 mph")));
            onView(ViewMatchers.withId(R.id.cloudCoverText)).check(matches(withSubstring("95%")));
        }

        // verify the request to mock web server
        try {
            RecordedRequest request = mockWeatherServer.takeRequest();
            assertEquals(String.format("/data/2.5/weather?lat=%s&lon=%s&units=%s&appid=%s", expectedLatitude, expectedLongitude, expectedUnits, testApiKey), request.getPath());
        } catch (InterruptedException iex) {
            fail("Failed to get request and url from mock server");
        }
    }

    @Test
    public void testMockLocationNotFound() {
        // mock web server response
        mockWeatherServer.enqueue(new MockResponse().setResponseCode(404).setBody("{\"message\": \"Location not found!\"}"));

        Double expectedLatitude = 25.0;
        Double expectedLongitude = 40.0;

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), DetailsActivity.class);
        intent.putExtra("locationName", "Austin, TX, US");
        intent.putExtra("latitude", expectedLatitude);
        intent.putExtra("longitude", expectedLongitude);

        // verify UI elements match mock data
        try (ActivityScenario<DetailsActivity> ignored = ActivityScenario.launch(intent)) {
            onView(withSubstring("404 error retrieving weather for location: Austin, TX, US"))
                    .inRoot(new TestUtils.ToastMatcher())
                    .check(matches(isDisplayed()));
        }

        // verify the request to mock web server
        try {
            RecordedRequest request = mockWeatherServer.takeRequest();
            assertEquals(String.format("/data/2.5/weather?lat=%s&lon=%s&units=%s&appid=%s", expectedLatitude, expectedLongitude, expectedUnits, testApiKey), request.getPath());
        } catch (InterruptedException iex) {
            fail("Failed to get request and url from mock server");
        }
    }
}

