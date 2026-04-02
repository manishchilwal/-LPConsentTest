package com.example.lpconsenttest;

import android.app.Application;

import com.leanplum.Leanplum;
import com.leanplum.annotations.Parser;

public class LPConsentApp extends Application {

    public static final String APP_ID = BuildConfig.LEANPLUM_APP_ID;
    public static final String DEV_KEY = BuildConfig.LEANPLUM_DEV_KEY;
    public static final String PROD_KEY = BuildConfig.LEANPLUM_PROD_KEY;

    private static boolean leanplumStarted = false;

    @Override
    public void onCreate() {
        super.onCreate();

        // Only initialize Leanplum if user has previously consented
        if (ConsentManager.hasConsentBeenGiven(this) && ConsentManager.hasConsented(this)) {
            startLeanplum();
        }
    }

    public void startLeanplum() {
        if (leanplumStarted) return;

        Leanplum.setApplicationContext(this);
        Parser.parseVariables(this);

        if (BuildConfig.DEBUG) {
            Leanplum.setAppIdForDevelopmentMode(APP_ID, DEV_KEY);
        } else {
            Leanplum.setAppIdForProductionMode(APP_ID, PROD_KEY);
        }

        Leanplum.start(this);
        leanplumStarted = true;
    }

    public static boolean isLeanplumStarted() {
        return leanplumStarted;
    }
}
