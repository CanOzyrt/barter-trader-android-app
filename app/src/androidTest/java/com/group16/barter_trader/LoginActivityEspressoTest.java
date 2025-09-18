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

import android.os.SystemClock;

@RunWith(AndroidJUnit4.class)
public class LoginActivityEspressoTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule = new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void testUIComponentsDisplayed() {
        // Check if the UI components are displayed
        onView(withId(R.id.editTextLoginEmail)).check(matches(isDisplayed()));
        onView(withId(R.id.editTextLoginPassword)).check(matches(isDisplayed()));
        onView(withId(R.id.buttonLogin)).check(matches(isDisplayed()));
        onView(withId(R.id.textViewRegister)).check(matches(isDisplayed()));
    }

    @Test
    public void testMissingPassword() {
        // Set the email and password fields
        onView(withId(R.id.editTextLoginEmail)).perform(typeText("sam@dal.ca"), closeSoftKeyboard());
        onView(withId(R.id.editTextLoginPassword)).perform(typeText(""), closeSoftKeyboard());

        // Click the login button
        onView(withId(R.id.buttonLogin)).perform(click());

        // Check if the correct Snackbar message is displayed
        onView(withText("Please enter both email and password."))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testInvalidCredentials() {
        // Set incorrect email and password
        onView(withId(R.id.editTextLoginEmail)).perform(typeText("wrongemail@domain.com"), closeSoftKeyboard());
        onView(withId(R.id.editTextLoginPassword)).perform(typeText("wrongpassword"), closeSoftKeyboard());

        onView(withId(R.id.buttonLogin)).perform(click());

        onView(withText(R.string.login_failed))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testNonExistentAccount() {
        // Set email and password for a non-existent account
        onView(withId(R.id.editTextLoginEmail)).perform(typeText("nonexistent@domain.com"), closeSoftKeyboard());
        onView(withId(R.id.editTextLoginPassword)).perform(typeText("somepassword"), closeSoftKeyboard());

        // Click the login button
        onView(withId(R.id.buttonLogin)).perform(click());

        // Check if the correct Snackbar message is displayed for a non-existent account
        onView(withText(R.string.login_failed))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testRedirectToRegistration() {
        // Click the register text view
        onView(withId(R.id.textViewRegister)).perform(click());

        // Check if the RegisterActivity is displayed
        onView(withId(R.id.editTextName)).check(matches(isDisplayed()));
    }


}
