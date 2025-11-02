package com.example.nomadnavigator.ui.theme;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

public class ThemePreferences {

    private static final String PREFS_NAME = "nomad_theme_prefs";
    private static final String KEY_THEME = "app_theme";

    private final SharedPreferences preferences;

    public ThemePreferences(@NonNull Context context) {
        this.preferences = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @NonNull
    public AppTheme getAppTheme() {
        String stored = preferences.getString(KEY_THEME, AppTheme.SYSTEM.name());
        try {
            return AppTheme.valueOf(stored);
        } catch (IllegalArgumentException ex) {
            return AppTheme.SYSTEM;
        }
    }

    public void setAppTheme(@NonNull AppTheme theme) {
        preferences.edit().putString(KEY_THEME, theme.name()).apply();
    }
}
