package com.example.lpconsenttest;

import android.content.Context;
import android.content.SharedPreferences;

public class ConsentManager {

    private static final String PREFS_NAME = "lp_consent_prefs";
    private static final String KEY_CONSENT = "gdpr_consent";
    private static final String KEY_CONSENT_GIVEN = "consent_given";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void setConsent(Context context, boolean consented) {
        getPrefs(context).edit()
                .putBoolean(KEY_CONSENT, consented)
                .putBoolean(KEY_CONSENT_GIVEN, true)
                .apply();
    }

    public static boolean hasConsented(Context context) {
        return getPrefs(context).getBoolean(KEY_CONSENT, false);
    }

    public static boolean hasConsentBeenGiven(Context context) {
        return getPrefs(context).getBoolean(KEY_CONSENT_GIVEN, false);
    }

    public static void clearConsent(Context context) {
        getPrefs(context).edit().clear().apply();
    }
}
