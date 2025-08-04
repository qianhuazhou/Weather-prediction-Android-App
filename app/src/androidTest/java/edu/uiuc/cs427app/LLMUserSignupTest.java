package edu.uiuc.cs427app;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.action.ViewActions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import static edu.uiuc.cs427app.utils.TestUtils.waitFor;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import edu.uiuc.cs427app.service.AuthProvider;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class LLMUserSignupTest {

    private static final String validUsername = "validuser@example.com";
    private static final String validPassword = "validPassword123";

    @Before
    public void setUp() {
        // mock auths
        FirebaseAuth mockAuth = mock(FirebaseAuth.class);
        FirebaseUser mockUser = mock(FirebaseUser.class);
        AuthResult mockAuthResult = mock(AuthResult.class);
        when(mockUser.getUid()).thenReturn(UserIdHelper.getUserId());
        when(mockAuth.getCurrentUser()).thenReturn(mockUser);

        Task<AuthResult> mockTask = mock(Task.class);
        when(mockAuth.createUserWithEmailAndPassword(validUsername, validPassword)).thenReturn(mockTask);
        when(mockTask.isSuccessful()).thenReturn(true);
        when(mockTask.getResult()).thenReturn(mockAuthResult);
        when(mockAuthResult.getUser()).thenReturn(mockUser);

        AuthProvider.setAuth(mockAuth);

        ActivityScenario.launch(SignupActivity.class);
    }

    @Test
    public void LLMtestEmptyEmailShowsError() {
        onView(withId(R.id.editTextPassword)).perform(typeText("password123"), closeSoftKeyboard());
        onView(withId(R.id.buttonSignup)).perform(click());
        onView(withId(R.id.editTextEmail)).check(matches(hasErrorText("Email is required!")));
    }

    @Test
    public void LLMtestEmptyPasswordShowsError() {
        onView(withId(R.id.editTextEmail)).perform(typeText("test@example.com"), closeSoftKeyboard());
        onView(withId(R.id.buttonSignup)).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.editTextPassword)).check(matches(hasErrorText("Password is required!")));
    }

    @Test
    public void LLMtestShortPasswordShowsError() {
        onView(withId(R.id.editTextEmail)).perform(typeText("test@example.com"), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword)).perform(typeText("123"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.buttonSignup)).perform(click());
        onView(withId(R.id.editTextPassword)).check(matches(hasErrorText("Password must be at least 6 characters!")));
    }

    @Test
    public void LLMtestNavigateToLoginScreen() {
        onView(withId(R.id.buttonLogin)).perform(click());
        // Assume LoginActivity has a unique view, like R.id.loginScreenTitle
        //document had to change this
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.loginButton)).check(matches(isDisplayed()));
    }

    @Test
    public void LLMtestSuccessfulSignupFlow_ShowsProgressBar() {
        onView(withId(R.id.editTextEmail)).perform(typeText("validuser@example.com"), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword)).perform(typeText("validPassword123"), closeSoftKeyboard());
        onView(withId(R.id.buttonSignup)).perform(click());
        onView(isRoot()).perform(waitFor(2000));
        onView(withId(R.id.progressBar)).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
    }
}
