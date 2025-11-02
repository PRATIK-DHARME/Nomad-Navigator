package com.example.nomadnavigator.data.remote.overpass.dto;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class OverpassResponse {

    @SerializedName("elements")
    private List<Element> elements;

    public List<Element> getElements() {
        return elements == null ? Collections.emptyList() : elements;
    }

    public static class Element {
        @SerializedName("type")
        private String type;
        @SerializedName("id")
        private long id;
        @SerializedName("lat")
        private Double lat;
        @SerializedName("lon")
        private Double lon;
        @SerializedName("center")
        private Center center;
        @SerializedName("tags")
        private Map<String, String> tags;

        public String getType() {
            return type;
        }

        public long getId() {
            return id;
        }

        public Double getLat() {
            return lat;
        }

        public Double getLon() {
            return lon;
        }

        public Center getCenter() {
            return center;
        }

        public Map<String, String> getTags() {
            return tags == null ? Collections.emptyMap() : tags;
        }
    }

    public static class Center {
        @SerializedName("lat")
        private double lat;
        @SerializedName("lon")
        private double lon;

        public double getLat() {
            return lat;
        }

        public double getLon() {
            return lon;
        }
    }
}
