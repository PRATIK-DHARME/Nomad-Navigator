package com.example.nomadnavigator.domain.model;

import androidx.annotation.Nullable;

public class Facility {
    private final String id;
    private final String name;
    private final Coordinates coordinates;

    public Facility(String id, @Nullable String name, Coordinates coordinates) {
        this.id = id;
        this.name = name;
        this.coordinates = coordinates;
    }

    public String getId() {
        return id;
    }

    @Nullable
    public String getName() {
        return name;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }
}
