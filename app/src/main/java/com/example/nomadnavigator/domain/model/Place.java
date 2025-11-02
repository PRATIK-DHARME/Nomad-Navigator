package com.example.nomadnavigator.domain.model;

import androidx.annotation.Nullable;

public class Place {
    private final String id;
    private final String xid;
    private final String name;
    private final String categoryKinds;
    private final Coordinates coordinates;
    @Nullable
    private final Double distanceMeters;
    @Nullable
    private final String description;

    public Place(
        String id,
        String xid,
        String name,
        String categoryKinds,
        Coordinates coordinates,
        @Nullable Double distanceMeters,
        @Nullable String description
    ) {
        this.id = id;
        this.xid = xid;
        this.name = name;
        this.categoryKinds = categoryKinds;
        this.coordinates = coordinates;
        this.distanceMeters = distanceMeters;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getXid() {
        return xid;
    }

    public String getName() {
        return name;
    }

    public String getCategoryKinds() {
        return categoryKinds;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    @Nullable
    public Double getDistanceMeters() {
        return distanceMeters;
    }

    @Nullable
    public String getDescription() {
        return description;
    }
}
