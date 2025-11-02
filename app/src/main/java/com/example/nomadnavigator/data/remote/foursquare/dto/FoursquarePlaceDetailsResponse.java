package com.example.nomadnavigator.data.remote.foursquare.dto;

import com.google.gson.annotations.SerializedName;

public class FoursquarePlaceDetailsResponse {

    @SerializedName("fsq_id")
    private String fsqId;
    @SerializedName("name")
    private String name;
    @SerializedName("popularity")
    private Double popularity;

    public String getFsqId() {
        return fsqId;
    }

    public String getName() {
        return name;
    }

    public Double getPopularity() {
        return popularity;
    }
}
