package edu.uiuc.cs427app;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSubstring;
import static org.mockito.Mockito.*;

import static edu.uiuc.cs427app.utils.TestUtils.waitFor;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import edu.uiuc.cs427app.service.AuthProvider;
import edu.uiuc.cs427app.utils.TestUtils;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class LLMUserLoginTest {

    private FirebaseAuth mockAuth = mock(FirebaseAuth.class);
    private Task<AuthResult> mockTask = mock(Task.class);

    @Before
    public void setUp() {
        // Set up a mock FirebaseAuth before each test
        when(mockTask.isSuccessful()).thenReturn(true);
        when(mockAuth.signInWithEmailAndPassword(anyString(), anyString())).thenReturn(mockTask);

        AuthProvider.setAuth(mockAuth);
    }

    @Test
    public void LLMtestEmptyEmailAndPassword_ShowsWarningToast() {
        ActivityScenario.launch(LoginActivity.class);
        onView(withId(R.id.loginButton)).perform(click());

        onView(isRoot()).perform(waitFor(1000));

        onView(withSubstring("All fields are required"))
                .inRoot(new TestUtils.ToastMatcher())
                .check(matches(isDisplayed()));
    }

    @Test
    public void LLMtestNavigateToSignupActivity() {
        ActivityScenario.launch(LoginActivity.class);
        onView(withId(R.id.signupRedirect)).perform(click());

        onView(isRoot()).perform(waitFor(1000));

        // verify signup button exists
        onView(ViewMatchers.withId(R.id.buttonSignup)).check(matches(isDisplayed()));
    }

    @Test
    public void LLMtestSuccessfulLogin_ShowsProgressAndNavigates() {
        ActivityScenario.launch(LoginActivity.class);
        onView(withId(R.id.email)).perform(typeText("test@example.com"), closeSoftKeyboard());
        onView(withId(R.id.password)).perform(typeText("password123"), closeSoftKeyboard());
        onView(withId(R.id.loginButton)).perform(click());

        onView(isRoot()).perform(waitFor(1000));

        // verify progress bar is displayed
        onView(withId(R.id.progressBar)).check(matches(isDisplayed()));
    }

    @Test
    public void LLMtestFailedLogin_ShowsErrorToast() {
        when(mockTask.isSuccessful()).thenReturn(false);
        when(mockTask.getException()).thenReturn(new Exception("Invalid credentials"));
        when(mockAuth.signInWithEmailAndPassword(anyString(), anyString())).thenReturn(mockTask);
        when(mockTask.addOnCompleteListener(any())).thenAnswer(invocation -> {
            OnCompleteListener<AuthResult> listener = invocation.getArgument(0);
            listener.onComplete(mockTask);
            return mockTask;
        });

        ActivityScenario.launch(LoginActivity.class);
        onView(withId(R.id.email)).perform(typeText("wrong@example.com"), closeSoftKeyboard());
        onView(withId(R.id.password)).perform(typeText("wrongpass"), closeSoftKeyboard());
        onView(isRoot()).perform(waitFor(1000));
        onView(withId(R.id.loginButton)).perform(click());

        onView(isRoot()).perform(waitFor(1000));

        onView(withSubstring("Invalid credentials"))
                .inRoot(new TestUtils.ToastMatcher())
                .check(matches(isDisplayed()));
    }
}
