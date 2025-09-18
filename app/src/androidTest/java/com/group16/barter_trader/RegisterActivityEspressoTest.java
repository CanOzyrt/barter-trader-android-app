package com.group16.barter_trader;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;


@RunWith(AndroidJUnit4.class)
public class RegisterActivityEspressoTest {

    @Rule
    public ActivityScenarioRule<RegisterActivity> activityRule = new ActivityScenarioRule<>(RegisterActivity.class);

    @Test
    public void testUIComponentsDisplayed() {
        onView(withId(R.id.editTextName)).check(matches(isDisplayed()));
        onView(withId(R.id.editTextEmailAddress)).check(matches(isDisplayed()));
        onView(withId(R.id.editTextPassword)).check(matches(isDisplayed()));
        onView(withId(R.id.editTextPasswordConfirmation)).check(matches(isDisplayed()));
        onView(withId(R.id.buttonRegister)).check(matches(isDisplayed()));
    }

    @Test
    public void testMissingPassword() {
        // Set the email and password fields to empty
        onView(withId(R.id.editTextEmailAddress)).perform(typeText("sam@dal.ca"), closeSoftKeyboard());
        onView(withId(R.id.editTextPassword)).perform(typeText(""), closeSoftKeyboard());

        // Click the register button
        onView(withId(R.id.buttonRegister)).perform(click());

        // Check if the correct Snackbar message is displayed
        onView(withText("Please enter both email and password."))
                .check(matches(isDisplayed()));
    }
}

