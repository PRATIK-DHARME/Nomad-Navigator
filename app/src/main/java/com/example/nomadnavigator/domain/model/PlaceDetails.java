package com.example.nomadnavigator.domain.model;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.List;

public class PlaceDetails {
    private final String xid;
    private final String name;
    @Nullable
    private final String summary;
    @Nullable
    private final String description;
    @Nullable
    private final String address;
    @Nullable
    private final String photoUrl;
    private final List<String> imageUrls;
    private final Coordinates coordinates;

    public PlaceDetails(
        String xid,
        String name,
        @Nullable String summary,
        @Nullable String description,
        @Nullable String address,
        @Nullable String photoUrl,
        List<String> imageUrls,
        Coordinates coordinates
    ) {
        this.xid = xid;
        this.name = name;
        this.summary = summary;
        this.description = description;
        this.address = address;
        this.photoUrl = photoUrl;
        this.imageUrls = imageUrls == null ? Collections.emptyList() : Collections.unmodifiableList(imageUrls);
        this.coordinates = coordinates;
    }

    public String getXid() {
        return xid;
    }

    public String getName() {
        return name;
    }

    @Nullable
    public String getSummary() {
        return summary;
    }

    @Nullable
    public String getDescription() {
        return description;
    }

    @Nullable
    public String getAddress() {
        return address;
    }

    @Nullable
    public String getPhotoUrl() {
        return photoUrl;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }
}
