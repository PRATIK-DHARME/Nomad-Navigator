package com.example.nomadnavigator.data.remote.geoapify.dto;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

public class GeoapifyPlaceDetailsResponse {

    @SerializedName("features")
    private List<Feature> features;

    public List<Feature> getFeatures() {
        return features == null ? Collections.emptyList() : features;
    }

    public static class Feature {
        @SerializedName("properties")
        private Properties properties;
        @SerializedName("geometry")
        private GeoapifyPlacesResponse.Geometry geometry;

        public Properties getProperties() {
            return properties;
        }

        public GeoapifyPlacesResponse.Geometry getGeometry() {
            return geometry;
        }
    }

    public static class Properties {
        @SerializedName("place_id")
        private String placeId;
        @SerializedName("name")
        private String name;
        @SerializedName("formatted")
        private String formattedAddress;
        @SerializedName("address_line1")
        private String addressLine1;
        @SerializedName("address_line2")
        private String addressLine2;
        @SerializedName("categories")
        private List<String> categories;
        @SerializedName("lon")
        private Double lon;
        @SerializedName("lat")
        private Double lat;
        @SerializedName("datasource")
        private GeoapifyPlacesResponse.Datasource datasource;
        @SerializedName("rank")
        private GeoapifyPlacesResponse.Rank rank;
        @SerializedName("website")
        private String website;
        @SerializedName("opening_hours")
        private String openingHours;
        @SerializedName("details")
        private DetailBlock details;

        public String getPlaceId() {
            return placeId;
        }

        public String getName() {
            return name;
        }

        public String getFormattedAddress() {
            return formattedAddress;
        }

        public String getAddressLine1() {
            return addressLine1;
        }

        public String getAddressLine2() {
            return addressLine2;
        }

        public List<String> getCategories() {
            return categories == null ? Collections.emptyList() : categories;
        }

        public Double getLon() {
            return lon;
        }

        public Double getLat() {
            return lat;
        }

        public GeoapifyPlacesResponse.Datasource getDatasource() {
            return datasource;
        }

        public GeoapifyPlacesResponse.Rank getRank() {
            return rank;
        }

        public String getWebsite() {
            return website;
        }

        public String getOpeningHours() {
            return openingHours;
        }

        public DetailBlock getDetails() {
            return details;
        }
    }

    public static class DetailBlock {
        @SerializedName("description")
        private String description;
        @SerializedName("image")
        private String image;

        public String getDescription() {
            return description;
        }

        public String getImage() {
            return image;
        }
    }
}
