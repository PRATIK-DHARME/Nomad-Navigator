package com.example.nomadnavigator.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "saved_places")
public class SavedPlaceEntity {

    @PrimaryKey
    @NonNull
    private String xid;
    private String name;
    private String summary;
    private String address;
    private double latitude;
    private double longitude;
    private String photoUrl;

    @Ignore
    public SavedPlaceEntity(@NonNull String xid, String name, String summary, String address, double latitude, double longitude, String photoUrl) {
        this.xid = xid;
        this.name = name;
        this.summary = summary;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.photoUrl = photoUrl;
    }

    public SavedPlaceEntity() {
        // Required by Room
    }

    @NonNull
    public String getXid() {
        return xid;
    }

    public void setXid(@NonNull String xid) {
        this.xid = xid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }
}
