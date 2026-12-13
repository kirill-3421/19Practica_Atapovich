package com.example.pz19_1_atapovich;

import android.content.SharedPreferences;

public class Transform {

    public static int parseIntOrDefault(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static void SaveUser(SharedPreferences sp, String login, String password) {
        SharedPreferences.Editor e = sp.edit();
        e.putString("login", login);
        e.putString("password", password);
        e.apply();
    }
}
