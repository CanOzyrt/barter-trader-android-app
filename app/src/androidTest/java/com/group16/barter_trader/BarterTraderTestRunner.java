package com.group16.barter_trader;
import android.app.Application;
import android.content.Context;

import androidx.test.runner.AndroidJUnitRunner;

public class BarterTraderTestRunner extends AndroidJUnitRunner {
    @Override
    public Application newApplication(ClassLoader cl, String className, Context context) throws ClassNotFoundException, InstantiationException, IllegalAccessException {
        return super.newApplication(cl, TestApplication.class.getName(), context);
    }
}
