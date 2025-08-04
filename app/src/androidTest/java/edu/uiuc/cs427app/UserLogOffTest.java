package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static edu.uiuc.cs427app.utils.TestUtils.waitFor;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import edu.uiuc.cs427app.service.AuthProvider;

@RunWith(AndroidJUnit4.class)
public class UserLogOffTest {

    private FirebaseAuth fakeAuth;
    private FirebaseUser fakeUser;

    @Before
    public void setUp() throws Exception {
        fakeAuth = mock(FirebaseAuth.class);
        fakeUser = mock(FirebaseUser.class);
        when(fakeUser.getUid()).thenReturn(UserIdHelper.getUserId());
        when(fakeAuth.getCurrentUser()).thenReturn(fakeUser);
        AuthProvider.setAuth(fakeAuth);
    }

    @Test
    public void testUserLogOff() {
        // Launch the UserLocationsActivity.
        ActivityScenario.launch(UserLocationsActivity.class);
        onView(isRoot()).perform(waitFor(1000));

        // Click on the logout button.
        onView(withId(R.id.buttonLogout)).perform(click());
        onView(isRoot()).perform(waitFor(1000));

        // Verify redirected back to LoginActivity screen.
        onView(withId(R.id.loginButton)).check(matches(isDisplayed()));
    }
}