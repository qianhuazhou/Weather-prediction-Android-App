package edu.uiuc.cs427app;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import static edu.uiuc.cs427app.utils.TestUtils.waitFor;
import static org.hamcrest.Matchers.containsString;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;

import edu.uiuc.cs427app.clients.OpenWeatherLocationClient;
import edu.uiuc.cs427app.clients.OpenWeatherLocationClientProvider;
import edu.uiuc.cs427app.clients.openweather.OpenWeatherLocationClientBuilder;
import edu.uiuc.cs427app.service.AuthProvider;
import edu.uiuc.cs427app.utils.TestUtils;

@RunWith(AndroidJUnit4.class)
public class AddCityActivityTest {

    private FirebaseAuth fakeAuth;
    private FirebaseUser fakeUser;

    @Before
    public void setUp() {
        fakeAuth = mock(FirebaseAuth.class);
        fakeUser = mock(FirebaseUser.class);
        when(fakeUser.getUid()).thenReturn(UserIdHelper.getUserId());
        when(fakeAuth.getCurrentUser()).thenReturn(fakeUser);
        AuthProvider.setAuth(fakeAuth);

        // use in-memory database
        Context context = ApplicationProvider.getApplicationContext();
        DatabaseManager.setInstance(new DatabaseManager(context, null));

        // use real OpenWeather location API
        OpenWeatherLocationClient client = new OpenWeatherLocationClientBuilder().setApiKey(BuildConfig.OPEN_WEATHER_API_KEY).build();
        OpenWeatherLocationClientProvider.setClient(client);
    }

    @Test
    public void testAddingMultipleCities() {

        // Launch activity
        ActivityScenario.launch(UserLocationsActivity.class);
        onView(isRoot()).perform(waitFor(500));

        //added chicago as first city
        onView(ViewMatchers.withId(R.id.buttonAddLocation)).check(matches(isDisplayed()));
        onView(ViewMatchers.withId(R.id.buttonAddLocation)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(ViewMatchers.withId(edu.uiuc.cs427app.R.id.editTextCityName)).check(matches(isDisplayed()));
        onView(ViewMatchers.withId(edu.uiuc.cs427app.R.id.editTextCityName)).perform(ViewActions.typeText("Chicago"));
        onView(ViewMatchers.withId(edu.uiuc.cs427app.R.id.editTextCityName)).perform(ViewActions.closeSoftKeyboard());
        onView(ViewMatchers.withId(R.id.buttonSaveCity)).perform(click());
        onView(isRoot()).perform(waitFor(1000));


        //added New York as Second city
        onView(ViewMatchers.withId(R.id.buttonAddLocation)).check(matches(isDisplayed()));
        onView(ViewMatchers.withId(R.id.buttonAddLocation)).perform(click());
        onView(isRoot()).perform(waitFor(1000));
        onView(ViewMatchers.withId(edu.uiuc.cs427app.R.id.editTextCityName)).check(matches(isDisplayed()));
        onView(ViewMatchers.withId(edu.uiuc.cs427app.R.id.editTextCityName)).perform(ViewActions.typeText("New York"));
        onView(ViewMatchers.withId(edu.uiuc.cs427app.R.id.editTextCityName)).perform(ViewActions.closeSoftKeyboard());
        onView(ViewMatchers.withId(R.id.buttonSaveCity)).perform(click());
        onView(isRoot()).perform(waitFor(1000));

        //Checking that both the cities has been successfully added.
        onView(withText(containsString("Chicago")))
                .check(matches(isDisplayed()));
        onView(withText(containsString("New York")))
                .check(matches(isDisplayed()));

    }

    @Test
    public void testEmptyCityName() {
        ActivityScenario.launch(UserLocationsActivity.class);
        onView(isRoot()).perform(waitFor(1000));
        onView(ViewMatchers.withId(R.id.buttonAddLocation)).check(matches(isDisplayed()));
        onView(ViewMatchers.withId(R.id.buttonAddLocation)).perform(click());
        onView(isRoot()).perform(waitFor(1000));
        onView(ViewMatchers.withId(edu.uiuc.cs427app.R.id.editTextCityName)).check(matches(isDisplayed()));
        onView(ViewMatchers.withId(edu.uiuc.cs427app.R.id.editTextCityName)).perform(ViewActions.typeText(""));
        onView(ViewMatchers.withId(edu.uiuc.cs427app.R.id.editTextCityName)).perform(ViewActions.closeSoftKeyboard());
        onView(ViewMatchers.withId(R.id.buttonSaveCity)).perform(click());

        onView(withSubstring("Please Enter Valid City"))
                .inRoot(new TestUtils.ToastMatcher())
                .check(matches(isDisplayed()));
    }

    @Test
    public void testInvalidCityName() {
        ActivityScenario.launch(UserLocationsActivity.class);
        onView(isRoot()).perform(waitFor(1000));
        onView(ViewMatchers.withId(R.id.buttonAddLocation)).check(matches(isDisplayed()));
        onView(ViewMatchers.withId(R.id.buttonAddLocation)).perform(click());
        onView(isRoot()).perform(waitFor(1000));
        onView(ViewMatchers.withId(edu.uiuc.cs427app.R.id.editTextCityName)).check(matches(isDisplayed()));
        onView(ViewMatchers.withId(edu.uiuc.cs427app.R.id.editTextCityName)).perform(ViewActions.typeText("RTYOP"));
        onView(ViewMatchers.withId(edu.uiuc.cs427app.R.id.editTextCityName)).perform(ViewActions.closeSoftKeyboard());
        onView(ViewMatchers.withId(R.id.buttonSaveCity)).perform(click());
        onView(isRoot()).perform(waitFor(500));
        onView(withText("No such location found!"))
                .inRoot(new TestUtils.ToastMatcher())
                .check(matches(isDisplayed()));
    }
}

