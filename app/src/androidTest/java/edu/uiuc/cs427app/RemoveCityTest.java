package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import static edu.uiuc.cs427app.utils.TestUtils.waitFor;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.action.ViewActions;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicInteger;

import edu.uiuc.cs427app.clients.OpenWeatherLocationClient;
import edu.uiuc.cs427app.clients.OpenWeatherLocationClientProvider;
import edu.uiuc.cs427app.clients.openweather.OpenWeatherLocationClientBuilder;
import edu.uiuc.cs427app.service.AuthProvider;

@RunWith(AndroidJUnit4.class)
public class RemoveCityTest {

    @Before
    public void setUp() {

        // 1) Mock FirebaseAuth.getInstance().getCurrentUser()
        // 1) Inject fake FirebaseAuth
        FirebaseAuth fakeAuth = mock(FirebaseAuth.class);
        FirebaseUser fakeUser = mock(FirebaseUser.class);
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
    public void testRemovingMultipleCities() {

        // Add cities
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

        // Figure out how many delete buttons exist in the container
        AtomicInteger deleteCount = new AtomicInteger();
        onView(withId(R.id.container))  // container Id to get all delete buttons
                .check((view, noView) -> {
                    if (noView != null) {
                        fail("No cities found to remove!");
                    }
                    ViewGroup parent = (ViewGroup) view;
                    for (int i = 0; i < parent.getChildCount(); i++) {
                        View row = parent.getChildAt(i);
                        if (row.findViewById(R.id.delete_button) != null) {
                            deleteCount.getAndIncrement();
                        }
                    }
                });

        // Click each delete button, always at index 0
        for (int i = 0; i < deleteCount.get(); i++) {
            onView(withIndex(withId(R.id.delete_button), 0)).perform(click());
            // wait for your UI to update
            onView(isRoot()).perform(waitFor(3000));
        }
        // Verify no button remain
        onView(withId(R.id.delete_button)) .check(doesNotExist());

        // Check that both the cities have been successfully removed.
        onView(withText(containsString("Chicago")))
                .check(doesNotExist());
        onView(withText(containsString("New York")))
                .check(doesNotExist());
    }


    public static Matcher<View> withIndex(final Matcher<View> matcher, final int index) {
        return new TypeSafeMatcher<>() {
            int current = 0;

            @Override
            public void describeTo(Description description) {
                description.appendText("withIndex: " + index + ": ");
                matcher.describeTo(description);
            }

            @Override
            protected boolean matchesSafely(View view) {
                if (!matcher.matches(view)) return false;
                return current++ == index;
            }
        };
    }


}
