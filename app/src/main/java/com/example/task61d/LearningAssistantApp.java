package com.example.task61d;

import android.app.Application;
import android.content.Context;

public class LearningAssistantApp extends Application {

    private static LearningAssistantApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    public static Context getAppContext() {
        return instance.getApplicationContext();
    }
}
