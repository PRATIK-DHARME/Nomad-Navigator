package com.example.nomadnavigator.data.remote.wikipedia.dto;

import com.google.gson.annotations.SerializedName;

public class WikipediaSummaryResponse {

    @SerializedName("title")
    private String title;
    @SerializedName("extract")
    private String extract;
    @SerializedName("description")
    private String description;
    @SerializedName("thumbnail")
    private Thumbnail thumbnail;

    public String getTitle() {
        return title;
    }

    public String getExtract() {
        return extract;
    }

    public String getDescription() {
        return description;
    }

    public Thumbnail getThumbnail() {
        return thumbnail;
    }

    public static class Thumbnail {
        @SerializedName("source")
        private String source;

        public String getSource() {
            return source;
        }
    }
}
