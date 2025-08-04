package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static edu.uiuc.cs427app.utils.TestUtils.waitFor;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

import edu.uiuc.cs427app.clients.OpenWeatherLocationClient;
import edu.uiuc.cs427app.clients.OpenWeatherLocationClientProvider;
import edu.uiuc.cs427app.clients.openweather.OpenWeatherLocationClientBuilder;
import edu.uiuc.cs427app.service.AuthProvider;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;

@RunWith(AndroidJUnit4.class)
public class MockUserLocationsActivityTest {
    private MockWebServer mockLocationServer;
    String testApiKey = "test-api-key";
    private final String mockSuccessLocationResponse = """
            [
              {
                "name": "Champaign",
                "local_names": {
                  "en": "Champaign"
                },
                "lat": 40.1164841,
                "lon": -88.2430932,
                "country": "US",
                "state": "Illinois"
              }
            ]
    """.trim();

    @Before
    public void setUp() throws IOException {
        // mock auths
        String mockId = UserIdHelper.getUserId();
        FirebaseAuth mockAuth = mock(FirebaseAuth.class);
        FirebaseUser mockUser = mock(FirebaseUser.class);
        when(mockUser.getUid()).thenReturn(mockId);
        when(mockAuth.getCurrentUser()).thenReturn(mockUser);

        AuthProvider.setAuth(mockAuth);

        // new in-memory database
        Context context = ApplicationProvider.getApplicationContext();
        DatabaseManager.setInstance(new DatabaseManager(context, null));

        // mock location server
        mockLocationServer = new MockWebServer();
        mockLocationServer.start();

        // real retrofit client
        OpenWeatherLocationClient locationClient = new OpenWeatherLocationClientBuilder()
                .setApiKey(testApiKey)
                .setBaseUrl(mockLocationServer.url("/").uri().toString())
                .build();

        OpenWeatherLocationClientProvider.setClient(locationClient);
    }

    @After
    public void tearDown() throws IOException {
        mockLocationServer.shutdown();
    }

    @Test
    public void testMockLocationSuccess() {
        // mock web server response
        mockLocationServer.enqueue(new MockResponse().setResponseCode(200).setBody(mockSuccessLocationResponse));

        String expectedLocation = "Chicago";
        int expectedLimit = 1;

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), AddCityActivity.class);

        // verify UI elements match mock data
        try (ActivityScenario<AddCityActivity> ignored = ActivityScenario.launch(intent)) {
            onView(isRoot()).perform(waitFor(1000));
            onView(withId(R.id.editTextCityName)).perform(ViewActions.typeText(expectedLocation));
            onView(withId(R.id.editTextCityName)).perform(ViewActions.closeSoftKeyboard());
            onView(withId(R.id.buttonSaveCity)).perform(click());

            onView(isRoot()).perform(waitFor(2000));
            // mock response is Champaign
            onView(withText(containsString("Champaign, Illinois, US"))).check(matches(isDisplayed()));

            // navigate to map
            Intents.init();
            onView(withText("Map")).perform(click());
            onView(isRoot()).perform(waitFor(2000));

            // verify map is displayed with mock lat/long
            onView(withId(R.id.map)).check(matches(isDisplayed()));
            intended(hasExtra("latitude", equalTo(40.1164841)));
            intended(hasExtra("longitude", equalTo(-88.2430932)));

            Intents.release();
        }

        // verify the request to mock web server
        try {
            RecordedRequest request = mockLocationServer.takeRequest();
            assertEquals(String.format("/geo/1.0/direct?q=%s&limit=%d&appid=%s", expectedLocation, expectedLimit, testApiKey), request.getPath());
        } catch (InterruptedException iex) {
            fail("Failed to get request and url from mock server");
        }
    }
}

