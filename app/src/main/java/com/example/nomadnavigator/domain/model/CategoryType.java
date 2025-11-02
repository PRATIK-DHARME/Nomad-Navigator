package com.example.nomadnavigator.domain.model;

import java.util.Arrays;
import java.util.List;

public enum CategoryType {
    ATTRACTIONS("interesting_places,sightseeing", "Attractions", "🏛", "interesting_places"),
    FOOD("foods,restaurants", "Food & Drink", "🍽", null),
    HOTELS("accomodations", "Hotels", "🛎", null),
    NATURE("natural", "Nature", "🌿", null),
    NIGHTLIFE("adult,nightclubs", "Nightlife", "🎶", null),
    SHOPPING("shops,malls", "Shopping", "🛍", null),
    ESSENTIALS("services,transport", "Essentials", "🧭", null),
    PUBLIC_TOILETS("service.public_service,service.restroom", "Public Toilets", "🚾", "amenity.toilet");

    private final String kinds;
    private final String displayName;
    private final String icon;
    private final String fallbackKinds;

    CategoryType(String kinds, String displayName, String icon, String fallbackKinds) {
        this.kinds = kinds;
        this.displayName = displayName;
        this.icon = icon;
        this.fallbackKinds = fallbackKinds;
    }

    public String getKinds() {
        return kinds;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }

    public String getFallbackKinds() {
        return fallbackKinds;
    }

    public static List<CategoryType> defaultCategories() {
        return Arrays.asList(values());
    }
}
