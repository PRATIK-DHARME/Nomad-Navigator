package com.example.nomadnavigator.data.remote.foursquare.dto;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

public class FoursquarePlacesSearchResponse {

    @SerializedName("results")
    private List<Result> results;

    public List<Result> getResults() {
        return results == null ? Collections.emptyList() : results;
    }

    public static class Result {
        @SerializedName("fsq_id")
        private String fsqId;
        @SerializedName("name")
        private String name;
        @SerializedName("distance")
        private Double distance;
        @SerializedName("location")
        private Location location;

        public String getFsqId() {
            return fsqId;
        }

        public String getName() {
            return name;
        }

        public Double getDistance() {
            return distance;
        }

        public Location getLocation() {
            return location;
        }
    }

    public static class Location {
        @SerializedName("latitude")
        private Double latitude;
        @SerializedName("longitude")
        private Double longitude;

        public Double getLatitude() {
            return latitude;
        }

        public Double getLongitude() {
            return longitude;
        }
    }
}
