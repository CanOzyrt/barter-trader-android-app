package com.group16.barter_trader;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;
import androidx.test.uiautomator.Until;

import com.group16.barter_trader.chat.models.Message;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ChatFeatureUIAutomatorTest {
    private static final int LAUNCH_TIMEOUT = 5000;
    private static final int TIMEOUT = 2000;
    final String launcherPackage = "com.group16.barter_trader";
    private UiDevice device;

    UiDevice uiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
    Context context = InstrumentationRegistry.getInstrumentation().getContext();

    // Login variables
    String[] user1Info = context.getResources().getStringArray(R.array.user1_info);
    final String user1Email = "test123@dal.ca";
    final String user1Password = "abc123*";
    final String userName = "TestUser123";

    // Message variables
    final String message1 = "Hello";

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
    }

    @Test
    public void testChatFromProviderDashboard() throws UiObjectNotFoundException {
        userLogin(user1Email, user1Password);

        SystemClock.sleep(TIMEOUT);

        UiObject2 chatBtn = device.findObject(By.res(launcherPackage + ":id/buttonChat"));
        chatBtn.click();
        SystemClock.sleep(TIMEOUT);

        UiObject userSelect1 = device.findObject(new UiSelector().text(user1Email));
        userSelect1.click();
        SystemClock.sleep(TIMEOUT);

        UiObject2 messageTextBox = device.findObject(By.res(launcherPackage + ":id/messageTextBox"));
        messageTextBox.setText(message1);

        UiObject2 sendButton = device.findObject(By.res(launcherPackage + ":id/sendButton"));
        sendButton.click();
        SystemClock.sleep(TIMEOUT);

        UiObject2 checkMessage1 = device.findObject(By.text(userName + ": " + message1));
        SystemClock.sleep(TIMEOUT);

        Assert.assertNotNull(checkMessage1);
    }

    // Helper methods
    public void userLogin(String emailAddress, String password) throws UiObjectNotFoundException {
        // Login User 1
        UiObject2 email = device.findObject(By.res(launcherPackage + ":id/editTextLoginEmail"));
        email.setText(emailAddress);
        UiObject2 pwd = device.findObject(By.res(launcherPackage + ":id/editTextLoginPassword"));
        pwd.setText(password);
        UiObject2 loginButton = device.findObject(By.res(launcherPackage + ":id/buttonLogin"));
        loginButton.click();
        SystemClock.sleep(TIMEOUT);
    }
}
