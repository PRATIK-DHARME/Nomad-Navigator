package com.example.nomadnavigator.data.remote.geoapify.dto;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

public class GeoapifyPlacesResponse {

    @SerializedName("features")
    private List<Feature> features;

    public List<Feature> getFeatures() {
        return features == null ? Collections.emptyList() : features;
    }

    public static class Feature {
        @SerializedName("properties")
        private Properties properties;
        @SerializedName("geometry")
        private Geometry geometry;

        public Properties getProperties() {
            return properties;
        }

        public Geometry getGeometry() {
            return geometry;
        }
    }

    public static class Geometry {
        @SerializedName("coordinates")
        private JsonElement coordinates;

        public JsonElement getCoordinates() {
            return coordinates;
        }
    }

    public static class Properties {
        @SerializedName("place_id")
        private String placeId;
        @SerializedName("name")
        private String name;
        @SerializedName("categories")
        private List<String> categories;
        @SerializedName("distance")
        private Double distance;
        @SerializedName("rank")
        private Rank rank;
        @SerializedName("country")
        private String country;
        @SerializedName("state")
        private String state;
        @SerializedName("city")
        private String city;
        @SerializedName("postcode")
        private String postcode;
        @SerializedName("street")
        private String street;
        @SerializedName("housenumber")
        private String houseNumber;
        @SerializedName("lon")
        private Double lon;
        @SerializedName("lat")
        private Double lat;
        @SerializedName("datasource")
        private Datasource datasource;

        public String getPlaceId() {
            return placeId;
        }

        public String getName() {
            return name;
        }

        public List<String> getCategories() {
            return categories == null ? Collections.emptyList() : categories;
        }

        public Double getDistance() {
            return distance;
        }

        public Rank getRank() {
            return rank;
        }

        public String getCountry() {
            return country;
        }

        public String getState() {
            return state;
        }

        public String getCity() {
            return city;
        }

        public String getPostcode() {
            return postcode;
        }

        public String getStreet() {
            return street;
        }

        public String getHouseNumber() {
            return houseNumber;
        }

        public Double getLon() {
            return lon;
        }

        public Double getLat() {
            return lat;
        }

        public Datasource getDatasource() {
            return datasource;
        }
    }

    public static class Rank {
        @SerializedName("confidence")
        private Double confidence;
        @SerializedName("importance")
        private Double importance;

        public Double getConfidence() {
            return confidence;
        }

        public Double getImportance() {
            return importance;
        }
    }

    public static class Datasource {
        @SerializedName("raw")
        private Raw raw;

        public Raw getRaw() {
            return raw;
        }

        public static class Raw {
            @SerializedName("wikidata")
            private String wikidataId;
            @SerializedName("wikipedia")
            private String wikipediaSlug;

            public String getWikidataId() {
                return wikidataId;
            }

            public String getWikipediaSlug() {
                return wikipediaSlug;
            }
        }
    }
}
