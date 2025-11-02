package com.example.nomadnavigator.data.remote.wikidata.dto;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class WikidataEntityResponse {

    @SerializedName("entities")
    private Map<String, Entity> entities;

    public Map<String, Entity> getEntities() {
        return entities == null ? Collections.emptyMap() : entities;
    }

    public static class Entity {
        @SerializedName("labels")
        private Map<String, TextValue> labels;
        @SerializedName("descriptions")
        private Map<String, TextValue> descriptions;
        @SerializedName("sitelinks")
        private Map<String, SiteLink> sitelinks;

        public Map<String, TextValue> getLabels() {
            return labels == null ? Collections.emptyMap() : labels;
        }

        public Map<String, TextValue> getDescriptions() {
            return descriptions == null ? Collections.emptyMap() : descriptions;
        }

        public Map<String, SiteLink> getSitelinks() {
            return sitelinks == null ? Collections.emptyMap() : sitelinks;
        }
    }

    public static class TextValue {
        @SerializedName("language")
        private String language;
        @SerializedName("value")
        private String value;

        public String getLanguage() {
            return language;
        }

        public String getValue() {
            return value;
        }
    }

    public static class SiteLink {
        @SerializedName("site")
        private String site;
        @SerializedName("title")
        private String title;

        public String getSite() {
            return site;
        }

        public String getTitle() {
            return title;
        }
    }
}
