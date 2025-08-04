package edu.uiuc.cs427app.utils;

import static androidx.test.espresso.matcher.ViewMatchers.isRoot;

import android.os.IBinder;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.test.espresso.Root;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;

import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;

public class TestUtils {

    /** Wait-for ViewAction using UiController.loopMainThreadForAtLeast(...) */
    public static ViewAction waitFor(final long millis) {
        return new ViewAction() {
            @Override public Matcher<View> getConstraints() { return isRoot(); }
            @Override public String getDescription() { return "Wait for " + millis + " ms."; }
            @Override
            public void perform(UiController uiController, View view) {
                uiController.loopMainThreadForAtLeast(millis);
            }
        };
    }

    @SuppressWarnings("deprecation")
    public static class ToastMatcher extends TypeSafeMatcher<Root> {

        @Override
        protected boolean matchesSafely(Root item) {
            int type = item.getWindowLayoutParams().get().type;
            if (type == WindowManager.LayoutParams.TYPE_TOAST) {
                IBinder windowToken = item.getDecorView().getWindowToken();
                IBinder appToken = item.getDecorView().getApplicationWindowToken();
                return windowToken == appToken;
            }
            return false;
        }

        @Override
        public void describeTo(Description description) {
            description.appendText("matching Toast objects");
        }
    }

    public static Matcher<View> nthChildOf(final Matcher<View> parentMatcher, final int childPosition) {
        return new TypeSafeMatcher<>() {
            @Override
            protected boolean matchesSafely(View item) {
                if (!(item.getParent() instanceof ViewGroup parent)) return false;

                return parentMatcher.matches(parent)
                        && parent.getChildAt(childPosition).equals(item);
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("matching nth child position");
            }
        };
    }
}
