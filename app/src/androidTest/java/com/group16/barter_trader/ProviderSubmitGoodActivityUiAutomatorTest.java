package com.group16.barter_trader;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.widget.EditText;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.sql.Time;


@RunWith(AndroidJUnit4.class)
public class ProviderSubmitGoodActivityUiAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    private static final int TIMEOUT = 2000;
    final String launcherPackage = "com.group16.barter_trader";
    private UiDevice device;

    // Login variables
    final String emailAddress = "test123@dal.ca";
    final String password = "abc123*";

    // Item variables
    final String productDetailText = "Test product";
    final String availableDateText = "2024-01-01";
    final String approximateValueText = "1000";
    final String itemCategoryText = "sports";
    final String[] exchangePreferencesText = {"boat", "home", "clothes"};
    final String[] exchangePreferencesText2 = {"boat", "sports"};

    @Before
    public void setUp() throws UiObjectNotFoundException, InterruptedException {
        device = UiDevice.getInstance(getInstrumentation());
        Context context = ApplicationProvider.getApplicationContext();
        final Intent appIntent = context.getPackageManager().getLaunchIntentForPackage(launcherPackage);
        appIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(appIntent);
        device.wait(Until.hasObject(By.pkg(launcherPackage).depth(0)), LAUNCH_TIMEOUT);

        // Switch to login page
        UiObject2 loginLink = device.findObject(By.res(launcherPackage+":id/textViewLogin"));
        loginLink.click();
        SystemClock.sleep(TIMEOUT);

        // Login
        UiObject2 email = device.findObject(By.res(launcherPackage + ":id/editTextLoginEmail"));
        email.setText(emailAddress);
        UiObject2 pwd = device.findObject(By.res(launcherPackage+":id/editTextLoginPassword"));
        pwd.setText(password);
        UiObject2 loginButton = device.findObject(By.res(launcherPackage+":id/buttonLogin"));
        loginButton.click();
        SystemClock.sleep(TIMEOUT);

        // Switch to ProvideGoodActivity
        UiObject provideGoodButton = device.findObject(new UiSelector().text("Provide an Item"));
        provideGoodButton.click();
        SystemClock.sleep(TIMEOUT);


        // Wait for the permission dialog to appear
        UiObject permissionDialog = new UiObject(new UiSelector().textContains("Allow barter_trader to access this device's location?"));
        boolean existORnot = permissionDialog.waitForExists(TIMEOUT); // Adjust the timeout as needed


        //if (permissionDialog.exists()) {
            //permissionDialog.waitForExists(TIMEOUT); // Adjust the timeout as needed

//        if (existORnot) {
            // Find the "Allow all the time" button and click it

        UiObject whileUsingTheAppButton = device.findObject(new UiSelector().text("While using the app"));
//                    new UiObject(new UiSelector().text("While using the app"));
        whileUsingTheAppButton.click();
//        }
        //}
    }

   /* @Test
    public void testExchangePreferenceUpdate() throws UiObjectNotFoundException {
        UiObject2 exchangePreferences = device.findObject(By.res(launcherPackage+":id/selectedCategoriesTextView"));

        // Select preferences 1
        exchangePreferences.click();
        SystemClock.sleep(TIMEOUT);
        for (String optionText : exchangePreferencesText) {
            UiObject checkbox = new UiObject(new UiSelector().text(optionText));
            checkbox.click();
        }
        UiObject okButton = new UiObject(new UiSelector().text("OK"));
        okButton.click();

        // Assert text update
        assertEquals(exchangePreferences.getText(), "boat, home, clothes");

        // Select preferences 2
        exchangePreferences.click();
        SystemClock.sleep(TIMEOUT);
        for (String optionText : exchangePreferencesText2) {
            UiObject checkbox = new UiObject(new UiSelector().text(optionText));
            checkbox.click();
        }
        okButton.click();

        // Assert text update
        assertEquals(exchangePreferences.getText(), "boat, sports");
    }*/

    @Test
    public void testCreateNewGood() throws UiObjectNotFoundException {
        UiObject2 productDetail = device.findObject(By.res(launcherPackage+":id/productDetails"));
        UiObject2 date = device.findObject(By.res(launcherPackage+":id/availabilityDate"));
        UiObject2 approxValue = device.findObject(By.res(launcherPackage+":id/approxValue"));
        UiObject2 itemCategory = device.findObject(By.res(launcherPackage+":id/itemCategorySpinner"));
        UiObject2 exchangePreferences = device.findObject(By.res(launcherPackage+":id/selectedCategoriesTextView"));
        UiObject2 submitButton = device.findObject(By.res(launcherPackage+":id/submitGood"));

        productDetail.setText(productDetailText);
        date.setText(availableDateText);
        approxValue.setText(approximateValueText);
        itemCategory.click();

        UiObject categorySpinnerItem = device.findObject(new UiSelector().text(itemCategoryText));
        categorySpinnerItem.click();

        // Select preferences 1
        exchangePreferences.click();
        SystemClock.sleep(TIMEOUT);
        for (String optionText : exchangePreferencesText) {
            UiObject checkbox = new UiObject(new UiSelector().text(optionText));
            checkbox.click();
        }
        UiObject okButton = new UiObject(new UiSelector().text("OK"));
        okButton.click();

        // Assert text update
        assertEquals(exchangePreferences.getText(), "boat, home, clothes");

        // Select preferences 2
        exchangePreferences.click();
        SystemClock.sleep(TIMEOUT);
        for (String optionText : exchangePreferencesText2) {
            UiObject checkbox = new UiObject(new UiSelector().text(optionText));
            checkbox.click();
        }
        okButton.click();

        // Assert text update
        assertEquals(exchangePreferences.getText(), "boat, sports");

        // Submit
        submitButton.click();

        // Wait for the Toast message to appear
        boolean isToastFound = waitForToast("Good was saved successfully! Please add another good for exchange!", 10000); // Adjust the timeout as needed

        // Assert the Toast message content
        if (isToastFound) {
            // The Toast message was found
            // Now you can compare its content
            //UiObject toast = new UiObject(new UiSelector().text("Good was saved successfully! Please add another good for exchange!"));
            //assertTrue("Toast message content is as expected", toast.exists());
            assertTrue("Toast message content is as expected", isToastFound);
        } else {
            // The Toast message did not appear within the timeout
            assertTrue("Toast message not found within the specified timeout", false);
        }
    }



    // Helper method
    public boolean waitForToast(String toastMessage, long timeout) {
        long startTime = System.currentTimeMillis();
        UiDevice uiDevice = UiDevice.getInstance();
        UiObject toast = new UiObject(new UiSelector().text(toastMessage));

        while (System.currentTimeMillis() - startTime < timeout) {
            if (toast.exists()) {
                return true; // Toast message found
            }

            // Sleep for a short duration before checking again
            uiDevice.waitForIdle();
            SystemClock.sleep(1000); // Adjust the sleep duration as needed
        }

        return false; // Toast message not found within the specified timeout
    }

}