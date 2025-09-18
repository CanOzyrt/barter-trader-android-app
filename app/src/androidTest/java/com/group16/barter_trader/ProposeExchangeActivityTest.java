package com.group16.barter_trader;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.core.StringContains.containsString;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;

import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import android.content.Intent;
import android.os.Bundle;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@RunWith(MockitoJUnitRunner.class)
public class ProposeExchangeActivityTest {
    private FirebaseDBHelper db;
    private FirebaseAuthHelper auth;
    private String userId;
    static Intent intent;
    public ActivityScenario<ProposeExchangeActivity> scenario;
    @Before
    public void setup(){
        intent = new Intent(ApplicationProvider.getApplicationContext(), ProposeExchangeActivity.class);

        Bundle bundle = new Bundle();

        Good good = new Good();
        good.setDetail("detail");
        good.setLocation(new FirebaseLatLng(0, 0));
        good.setGoodCategory("category");
        good.setApproxValue(0);

        List<String> preferences = new ArrayList<>();
        preferences.add("cat1");
        preferences.add("cat2");
        good.setExchangePreferences(preferences);

        bundle.putSerializable("selectedGood", good);
        intent.putExtras(bundle);

        userId = "1";
        db = Mockito.mock(FirebaseDBHelper.class);
        auth = Mockito.mock(FirebaseAuthHelper.class);


        Mockito.when(auth.getUserId()).thenReturn(userId);
        Good userGood = new Good();
        userGood.setDetail("user good detail");
        userGood.setLocation(new FirebaseLatLng(0, 0));
        userGood.setGoodCategory("user good category");
        userGood.setApproxValue(1);
        List<Good> userGoods = new ArrayList<>();
        userGoods.add(userGood);

        Mockito.doAnswer(ans -> {
            Consumer<List<Good>> consumer = ans.getArgument(2);
            consumer.accept(userGoods);
            return null;
        }).when(db).getUserGoodsWithCategory(any(), any(), any());
        ((TestApplication) ApplicationProvider.getApplicationContext()).setDBHelper(db);
        ((TestApplication) ApplicationProvider.getApplicationContext()).setAuthHelper(auth);
        scenario = ActivityScenario.launch(intent);
    }

    @Test
    public void testUIComponentsDisplayed() {
        // Check if the UI components are displayed
        onView(withId(R.id.selected_good_details)).check(matches(isDisplayed()));
        onView(withId(R.id.selected_good_location)).check(matches(isDisplayed()));
        onView(withId(R.id.selected_good_category)).check(matches(isDisplayed()));
        onView(withId(R.id.selected_good_approx_value)).check(matches(isDisplayed()));
    }

    @Test
    public void testCorrectGoodProperties(){
        onView(withId(R.id.selected_good_details)).check(matches(withText("detail")));
        onView(withId(R.id.selected_good_category)).check(matches(withText("category")));
        onView(withId(R.id.selected_good_approx_value)).check(matches(withText("0.0")));
    }

    @Test
    public void testCorrectOptions(){
        onView(withId(R.id.goods_spinner)).perform(click());
        onView((withText(containsString("user good detail")))).check(matches(isDisplayed()));
        Mockito.verify(db, Mockito.atLeastOnce()).getUserGoodsWithCategory(eq(userId), argThat(x -> true), any());
        assertTrue(true);
    }

}
