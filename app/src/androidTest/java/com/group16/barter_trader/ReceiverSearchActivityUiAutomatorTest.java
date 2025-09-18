package com.group16.barter_trader;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertNotNull;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.support.test.InstrumentationRegistry;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiScrollable;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ReceiverSearchActivityUiAutomatorTest {

    private static final int LAUNCH_TIMEOUT = 5000;
    private static final int TIMEOUT = 2000;
    final String launcherPackage = "com.group16.barter_trader";
    private UiDevice device;

    // Login variables
    final String emailAddress = "test123@dal.ca";
    final String password = "abc123*";

    @Before
    public void setUp() throws UiObjectNotFoundException, InterruptedException {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        final Intent appIntent = context.getPackageManager().getLaunchIntentForPackage(launcherPackage);
        appIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(appIntent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

        // Switch to login page
        UiObject2 loginLink = device.findObject(By.res(launcherPackage + ":id/textViewLogin"));
        loginLink.click();
        SystemClock.sleep(TIMEOUT);

        // Login
        UiObject2 email = device.findObject(By.res(launcherPackage + ":id/editTextLoginEmail"));
        email.setText(emailAddress);
        UiObject2 pwd = device.findObject(By.res(launcherPackage + ":id/editTextLoginPassword"));
        pwd.setText(password);
        UiObject2 loginButton = device.findObject(By.res(launcherPackage + ":id/buttonLogin"));
        loginButton.click();
        SystemClock.sleep(TIMEOUT);


        //switch to Receiver page
        UiObject2 menuButton = device.findObject(By.res("com.group16.barter_trader:id/providerToolbar"));
        if (menuButton != null) {
            menuButton.click();
            device.waitForIdle(500);
        } else {
            throw new UiObjectNotFoundException("Menu button not found");
        }


        UiObject2 roleSwitchOption = device.wait(Until.findObject(By.text("Switch Roles")), 5000);
        if (roleSwitchOption != null) {
            roleSwitchOption.click();
        } else {
            throw new UiObjectNotFoundException("Role Switch option not found");
        }



        UiObject2 searchButton = device.findObject(By.res("com.group16.barter_trader:id/searchItemButton"));
        searchButton.click();

        testSearchFilter();
    }
    @Test
    public void testSearchFilter() throws UiObjectNotFoundException {
        UiObject2 filterButton = device.findObject(By.text("Search Filter"));
        filterButton.click();

        UiObject2 categoryInput = device.findObject(By.res("com.group16.barter_trader:id/filter_product_name"));
        categoryInput.setText("boat");

        UiObject2 searchButton = device.findObject(By.res("com.group16.barter_trader:id/searchItemButton"));
        searchButton.click();

        UiScrollable resultScrollView = new UiScrollable(new UiSelector().scrollable(true));
        UiObject firstResult = resultScrollView.getChildByText(
                new UiSelector().resourceId("com.group16.barter_trader:id/detail"), "boat", true);
        assertNotNull("Search result not found", firstResult);
    }
}
