package com.group16.barter_trader;

import static androidx.test.espresso.Espresso.onView;
import static org.junit.Assert.assertEquals;

import android.support.test.rule.ActivityTestRule;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

@RunWith(MockitoJUnitRunner.class)
public class ProviderSubmitGoodActivityEspressoTest {
    private FirebaseDBHelper db;
    private FirebaseAuthHelper auth;

    public ActivityScenario<ProviderSubmitGoodActivity> scenario;

    @Before
    public void setUp() {
        auth = Mockito.mock(FirebaseAuthHelper.class);
        Mockito.when(auth.getUserId()).thenReturn("userId");
        ((TestApplication) ApplicationProvider.getApplicationContext()).setAuthHelper(auth);
        scenario = ActivityScenario.launch(ProviderSubmitGoodActivity.class).onActivity(activity -> {
            InstrumentationRegistry.getInstrumentation().getUiAutomation().grantRuntimePermission(activity.getPackageName(), "android.permission.ACCESS_COARSE_LOCATION");
            InstrumentationRegistry.getInstrumentation().getUiAutomation().grantRuntimePermission(activity.getPackageName(), "android.permission.ACCESS_FINE_LOCATION");
        });
    }

    @Rule
    public ActivityTestRule<ProviderSubmitGoodActivity> activityRule =
            new ActivityTestRule<>(ProviderSubmitGoodActivity.class);

    @Test
    public void testUIComponentsDisplayed() {
        onView(withId(R.id.productDetails)).check(matches(isDisplayed()));
        onView(withId(R.id.availabilityDate)).check(matches(isDisplayed()));
        onView(withId(R.id.approxValue)).check(matches(isDisplayed()));
        onView(withId(R.id.itemCategorySpinner)).check(matches(isDisplayed()));
        onView(withId(R.id.selectedCategoriesTextView)).check(matches(isDisplayed()));
        onView(withId(R.id.submitGood)).check(matches(isDisplayed()));
    }
}