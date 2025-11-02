package com.example.nomadnavigator.data.remote.wikipedia.dto;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

public class WikipediaMediaResponse {

    @SerializedName("items")
    private List<Item> items;

    public List<Item> getItems() {
        return items == null ? Collections.emptyList() : items;
    }

    public static class Item {
        @SerializedName("type")
        private String type;
        @SerializedName("title")
        private String title;
        @SerializedName("original")
        private MediaVariant original;
        @SerializedName("thumbnail")
        private MediaVariant thumbnail;

        public String getType() {
            return type;
        }

        public String getTitle() {
            return title;
        }

        public MediaVariant getOriginal() {
            return original;
        }

        public MediaVariant getThumbnail() {
            return thumbnail;
        }
    }

    public static class MediaVariant {
        @SerializedName("source")
        private String source;

        public String getSource() {
            return source;
        }
    }
}
