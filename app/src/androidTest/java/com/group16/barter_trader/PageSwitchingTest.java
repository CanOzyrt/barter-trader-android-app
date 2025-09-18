package com.group16.barter_trader;

import android.content.Context;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Assert;

import androidx.test.core.app.ActivityScenario;
import org.junit.Test;
import org.junit.runner.RunWith;

import android.widget.Button;


import static org.junit.Assert.*;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class PageSwitchingTest {


    @Test
    public void testExchangeButtonExist() {
        ActivityScenario<ProviderActivity> scene = ActivityScenario.launch(ProviderActivity.class);
        scene.onActivity(activity -> {
            Button button = activity.findViewById(R.id.exchangeHistory);
            assertNotNull(button);
        });

    }

    @Test
    public void testExchangeActivity() {
        ActivityScenario<ProviderActivity> scenario = ActivityScenario.launch(ProviderActivity.class);

        scenario.onActivity(activity -> {
            activity.findViewById(R.id.exchangeHistory).performClick();
        });

        ActivityScenario<ExchangeHistoryActivity> targetScenario = ActivityScenario.launch(ExchangeHistoryActivity.class);
        targetScenario.onActivity(Assert::assertNotNull);
        scenario.close();
        targetScenario.close();
    }
    @Test
    public void testRoleSwitchActivity() {
        ActivityScenario<ProviderActivity> scenario = ActivityScenario.launch(ProviderActivity.class);
        scenario.onActivity(activity -> {
            activity.findViewById(R.id.toggleRole).performClick();
        });
        ActivityScenario<ReceiverActivity> targetScenario = ActivityScenario.launch(ReceiverActivity.class).recreate();
        targetScenario.onActivity(Assert::assertNotNull);
        scenario.close();
        targetScenario.close();
    }
    @Test
    public void testSwitchButtonExist() {
        ActivityScenario<ProviderActivity> scene = ActivityScenario.launch(ProviderActivity.class);
        scene.onActivity(activity -> {
            Button button = activity.findViewById(R.id.toggleRole);
            assertNotNull(button);
        });

    }






    @Test
    public void useAppContext() {
        // Context of the app under test.
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.group16.barter_trader", appContext.getPackageName());
    }
}