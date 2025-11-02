package com.example.nomadnavigator.ui.theme;

import androidx.annotation.NonNull;

public enum AppTheme {
    SYSTEM("System default"),
    LIGHT("Light"),
    DARK("Dark");

    private final String label;

    AppTheme(String label) {
        this.label = label;
    }

    @NonNull
    public String getLabel() {
        return label;
    }
}
