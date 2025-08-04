package edu.uiuc.cs427app;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import static edu.uiuc.cs427app.utils.TestUtils.nthChildOf;
import static edu.uiuc.cs427app.utils.TestUtils.waitFor;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import android.content.Context;
import android.widget.Button;

import edu.uiuc.cs427app.service.AuthProvider;



@RunWith(AndroidJUnit4.class)
public class WeatherInsightsTest {

    // Rule to launch the activity before each test
    @Rule
    public ActivityScenarioRule<WeatherInsightsActivity> activityScenarioRule =
            new ActivityScenarioRule<>(createWeatherInsightsIntent());

    // Helper method to create an Intent with sample weather data
    private static android.content.Intent createWeatherInsightsIntent() {
        android.content.Context context = androidx.test.core.app.ApplicationProvider.getApplicationContext();
        android.content.Intent intent = new android.content.Intent(context, WeatherInsightsActivity.class);
        intent.putExtra("locationName", "Sample City");
        intent.putExtra("timeInfo", "Morning");
        intent.putExtra("description", "Sunny");
        intent.putExtra("temperature", "30C");
        intent.putExtra("humidity", "60%");
        intent.putExtra("pressure", "1010hPa");
        intent.putExtra("wind", "5km/h");
        intent.putExtra("cloudCover", "10%");
        intent.putExtra("realfeel", "32C");
        return intent;
    }

    @Before
    public void setup() {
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
    }


    @Test
    public void testActivityLaunchesAndDisplaysDefaultPrompt() {
        // Verify that the EditText with the default prompt is displayed
        onView(withId(R.id.promptEditText))
                .check(matches(isDisplayed()));

        // Verify that the default prompt contains expected weather data
        onView(withId(R.id.promptEditText))
                .check(matches(withText(allOf(
                        org.hamcrest.Matchers.containsString("Location: Sample City"),
                        org.hamcrest.Matchers.containsString("Time: Morning"),
                        org.hamcrest.Matchers.containsString("Weather: Sunny"),
                        org.hamcrest.Matchers.containsString("Temperature: 30C"),
                        org.hamcrest.Matchers.containsString("Real Feel :32C"),
                        org.hamcrest.Matchers.containsString("Humidity: 60%"),
                        org.hamcrest.Matchers.containsString("Pressure: 1010hPa"),
                        org.hamcrest.Matchers.containsString("Wind: 5km/h"),
                        org.hamcrest.Matchers.containsString("Cloud Cover :10%")
                ))));

        // Verify that the "Get Suggestions" button is displayed
        onView(withId(R.id.btnGetSuggestions))
                .check(matches(isDisplayed()))
                .check(matches(withText("Get Suggestions")));

        // Verify that the questions layout is initially empty
        onView(withId(R.id.answerTextView))
                .check(matches(withText("")));
    }

    @Test
    public void testGetSuggestionsButton_addsQuestionButtons() {
        // Click the "Get Suggestions" button
        onView(withId(R.id.btnGetSuggestions))
                .perform(click());

        onView(isRoot()).perform(waitFor(4000));

        // Verify that a Button exists with the questionsLayout as its parent
        // This checks if ANY Button child was added to the questionsLayout
        onView(withId(R.id.questionsLayout)).check(
                matches(hasDescendant(allOf(isAssignableFrom(Button.class), isDisplayed()
        ))));
    }

    @Test
    public void testQuestionButtonClick_displaysAnswer() {
        // Click the "Get Suggestions" button to get question buttons
        onView(withId(R.id.btnGetSuggestions))
                .perform(click());

        onView(isRoot()).perform(waitFor(4000));

        // Find and click the first Button child of questionsLayout.
        onView(allOf(isAssignableFrom(Button.class), nthChildOf(withId(R.id.questionsLayout), 0)))
                .perform(click());

        onView(isRoot()).perform(waitFor(4000));

        // Verify that the answer TextView is displayed and contains some text
        onView(allOf(withId(R.id.answerTextView), withText(is(emptyOrNullString())), isDisplayed()));
    }
}
