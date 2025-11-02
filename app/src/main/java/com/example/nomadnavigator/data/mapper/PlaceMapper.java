package com.example.nomadnavigator.data.mapper;

import androidx.annotation.Nullable;

import com.example.nomadnavigator.data.local.entity.SavedPlaceEntity;
import com.example.nomadnavigator.data.remote.geoapify.dto.GeoapifyPlaceDetailsResponse;
import com.example.nomadnavigator.data.remote.geoapify.dto.GeoapifyPlacesResponse;
import com.example.nomadnavigator.data.remote.overpass.dto.OverpassResponse;
import com.example.nomadnavigator.domain.model.Coordinates;
import com.example.nomadnavigator.domain.model.Facility;
import com.example.nomadnavigator.domain.model.Place;
import com.example.nomadnavigator.domain.model.PlaceDetails;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class PlaceMapper {

    public static final String GEOAPIFY_PREFIX = "geoapify:";
    public static final String OVERPASS_PREFIX = "overpass:";

    private PlaceMapper() {
        // no-op
    }

    public static final class WikiEnrichment {
        @Nullable
        private final String summary;
        @Nullable
        private final String description;
        private final List<String> imageUrls;

        public WikiEnrichment(@Nullable String summary, @Nullable String description, List<String> imageUrls) {
            this.summary = summary;
            this.description = description;
            this.imageUrls = imageUrls == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(imageUrls));
        }

        @Nullable
        public String getSummary() {
            return summary;
        }

        @Nullable
        public String getDescription() {
            return description;
        }

        public List<String> getImageUrls() {
            return imageUrls;
        }
    }

    @Nullable
    public static Place mapGeoapifyPlace(GeoapifyPlacesResponse.Feature feature) {
        if (feature == null) {
            return null;
        }
        GeoapifyPlacesResponse.Properties props = feature.getProperties();
        if (props == null) {
            return null;
        }
        Coordinates coordinates = propertiesToCoordinates(props);
        if (coordinates == null && feature.getGeometry() != null) {
            coordinates = geometryToCoordinates(feature.getGeometry());
        }
        if (coordinates == null) {
            return null;
        }
        String name = props.getName();
        if (name == null || name.trim().isEmpty()) {
            name = "Unnamed place";
        }
        List<String> categories = props.getCategories();
        String categoriesText = categories.isEmpty() ? "" : String.join(",", categories);

        return new Place(
            GEOAPIFY_PREFIX + props.getPlaceId(),
            GEOAPIFY_PREFIX + props.getPlaceId(),
            name,
            categoriesText,
            coordinates,
            props.getDistance(),
            buildGeoapifyDescription(props)
        );
    }

    public static PlaceDetails mapGeoapifyDetails(GeoapifyPlaceDetailsResponse.Feature feature, @Nullable WikiEnrichment enrichment) {
        GeoapifyPlaceDetailsResponse.Properties props = feature.getProperties();
        Coordinates coordinates = propertiesToCoordinates(props);
        if (coordinates == null) {
            coordinates = new Coordinates(0.0, 0.0);
        }

        String summary = enrichment != null && enrichment.getSummary() != null
            ? enrichment.getSummary()
            : (props.getDetails() != null ? props.getDetails().getDescription() : null);
        String description = enrichment != null && enrichment.getDescription() != null
            ? enrichment.getDescription()
            : (props.getDetails() != null ? props.getDetails().getDescription() : null);
        if (description == null && enrichment != null) {
            description = enrichment.getSummary();
        }
        String address = props.getFormattedAddress();
        if (address == null || address.trim().isEmpty()) {
            List<String> parts = new ArrayList<>();
            if (props.getAddressLine1() != null && !props.getAddressLine1().trim().isEmpty()) {
                parts.add(props.getAddressLine1().trim());
            }
            if (props.getAddressLine2() != null && !props.getAddressLine2().trim().isEmpty()) {
                parts.add(props.getAddressLine2().trim());
            }
            if (!parts.isEmpty()) {
                address = String.join(", ", parts);
            }
        }

        List<String> imageUrls = enrichment != null ? enrichment.getImageUrls() : Collections.emptyList();
        if (imageUrls.isEmpty() && props.getDetails() != null && props.getDetails().getImage() != null) {
            imageUrls = Collections.singletonList(props.getDetails().getImage());
        }

        String name = props.getName();
        if (name == null || name.trim().isEmpty()) {
            name = "Point of Interest";
        }

        return new PlaceDetails(
            GEOAPIFY_PREFIX + props.getPlaceId(),
            name,
            ellipsize(condenseWhitespace(summary), 240),
            condenseWhitespace(description),
            address,
            imageUrls.isEmpty() ? null : imageUrls.get(0),
            new ArrayList<>(imageUrls),
            coordinates
        );
    }

    @Nullable
    public static Place mapOverpassPlace(OverpassResponse.Element element) {
        if (element == null) {
            return null;
        }
        Coordinates coordinates;
        if (element.getLat() != null && element.getLon() != null) {
            coordinates = new Coordinates(element.getLat(), element.getLon());
        } else if (element.getCenter() != null) {
            coordinates = new Coordinates(element.getCenter().getLat(), element.getCenter().getLon());
        } else {
            return null;
        }

        Map<String, String> tags = element.getTags();
        String name = firstNonBlank(tags.get("name"), tags.get("alt_name"), "Unnamed place");

        String categories = joinNonBlank(
            tags.get("amenity"),
            tags.get("tourism"),
            tags.get("shop"),
            tags.get("leisure")
        );

        return new Place(
            OVERPASS_PREFIX + element.getType() + ":" + element.getId(),
            OVERPASS_PREFIX + element.getType() + ":" + element.getId(),
            name,
            categories.isEmpty() ? "openstreetmap" : categories,
            coordinates,
            null,
            buildOverpassDescription(tags)
        );
    }

    @Nullable
    public static Facility mapOverpassFacility(OverpassResponse.Element element) {
        Coordinates coordinates;
        if (element.getLat() != null && element.getLon() != null) {
            coordinates = new Coordinates(element.getLat(), element.getLon());
        } else if (element.getCenter() != null) {
            coordinates = new Coordinates(element.getCenter().getLat(), element.getCenter().getLon());
        } else {
            return null;
        }
        String id = OVERPASS_PREFIX + element.getType() + ":" + element.getId();
        return new Facility(id, element.getTags().get("name"), coordinates);
    }

    public static Place mapSavedEntityToPlace(SavedPlaceEntity entity) {
        return new Place(
            entity.getXid(),
            entity.getXid(),
            entity.getName(),
            "saved",
            new Coordinates(entity.getLatitude(), entity.getLongitude()),
            null,
            entity.getSummary() != null ? entity.getSummary() : entity.getAddress()
        );
    }

    public static PlaceDetails mapSavedEntityToDetails(SavedPlaceEntity entity) {
        List<String> images = entity.getPhotoUrl() == null ? Collections.emptyList() : Collections.singletonList(entity.getPhotoUrl());
        return new PlaceDetails(
            entity.getXid(),
            entity.getName(),
            ellipsize(condenseWhitespace(entity.getSummary()), 240),
            condenseWhitespace(entity.getSummary()),
            entity.getAddress(),
            entity.getPhotoUrl(),
            new ArrayList<>(images),
            new Coordinates(entity.getLatitude(), entity.getLongitude())
        );
    }

    public static SavedPlaceEntity mapDetailsToEntity(PlaceDetails details) {
        SavedPlaceEntity entity = new SavedPlaceEntity();
        entity.setXid(details.getXid());
        entity.setName(details.getName());
        entity.setSummary(details.getSummary());
        entity.setAddress(details.getAddress());
        entity.setLatitude(details.getCoordinates().getLatitude());
        entity.setLongitude(details.getCoordinates().getLongitude());
        entity.setPhotoUrl(details.getPhotoUrl());
        return entity;
    }

    @Nullable
    private static Coordinates propertiesToCoordinates(GeoapifyPlacesResponse.Properties properties) {
        if (properties == null) {
            return null;
        }
        Double lat = properties.getLat();
        Double lon = properties.getLon();
        if (lat != null && lon != null) {
            return new Coordinates(lat, lon);
        }
        return null;
    }

    @Nullable
    private static Coordinates propertiesToCoordinates(GeoapifyPlaceDetailsResponse.Properties properties) {
        if (properties == null) {
            return null;
        }
        Double lat = properties.getLat();
        Double lon = properties.getLon();
        if (lat != null && lon != null) {
            return new Coordinates(lat, lon);
        }
        return null;
    }

    @Nullable
    private static Coordinates geometryToCoordinates(GeoapifyPlacesResponse.Geometry geometry) {
        if (geometry == null) {
            return null;
        }
        Pair pair = extractLonLatPair(geometry.getCoordinates());
        if (pair == null) {
            return null;
        }
        return new Coordinates(pair.lat, pair.lon);
    }

    @Nullable
    private static Pair extractLonLatPair(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return null;
        }
        if (element.isJsonArray()) {
            JsonArray array = element.getAsJsonArray();
            if (array.size() >= 2) {
                JsonElement first = array.get(0);
                JsonElement second = array.get(1);
                if (first.isJsonPrimitive() && second.isJsonPrimitive()) {
                    JsonPrimitive lon = first.getAsJsonPrimitive();
                    JsonPrimitive lat = second.getAsJsonPrimitive();
                    if (lon.isNumber() && lat.isNumber()) {
                        return new Pair(lat.getAsDouble(), lon.getAsDouble());
                    }
                }
            }
            for (JsonElement child : array) {
                Pair found = extractLonLatPair(child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static String buildGeoapifyDescription(GeoapifyPlacesResponse.Properties props) {
        List<String> addressParts = new ArrayList<>();
        String house = joinNonBlank(props.getHouseNumber(), props.getStreet());
        if (!house.isEmpty()) {
            addressParts.add(house.trim());
        }
        addIfNotBlank(addressParts, props.getCity());
        addIfNotBlank(addressParts, props.getState());
        addIfNotBlank(addressParts, props.getCountry());
        if (!addressParts.isEmpty()) {
            return String.join(", ", addressParts);
        }

        List<String> categories = props.getCategories();
        for (String category : categories) {
            if (category == null) continue;
            String formatted = category.substring(category.lastIndexOf('.') + 1)
                .replace('_', ' ')
                .trim();
            if (!formatted.isEmpty()) {
                return capitalize(formatted);
            }
        }
        return null;
    }

    private static String buildOverpassDescription(Map<String, String> tags) {
        List<String> addressParts = new ArrayList<>();
        addIfNotBlank(addressParts, tags.get("addr:street"));
        addIfNotBlank(addressParts, tags.get("addr:city"));
        addIfNotBlank(addressParts, tags.get("addr:state"));
        addIfNotBlank(addressParts, tags.get("addr:country"));
        if (!addressParts.isEmpty()) {
            return String.join(", ", addressParts);
        }

        List<String> descriptors = new ArrayList<>();
        addIfNotBlank(descriptors, tags.get("tourism"));
        addIfNotBlank(descriptors, tags.get("amenity"));
        addIfNotBlank(descriptors, tags.get("leisure"));
        addIfNotBlank(descriptors, tags.get("natural"));
        addIfNotBlank(descriptors, tags.get("shop"));
        addIfNotBlank(descriptors, tags.get("historic"));
        addIfNotBlank(descriptors, tags.get("man_made"));

        if (!descriptors.isEmpty()) {
            return capitalize(descriptors.get(0).replace('_', ' '));
        }
        return null;
    }

    private static void addIfNotBlank(List<String> target, @Nullable String value) {
        if (value != null) {
            String trimmed = value.trim();
            if (!trimmed.isEmpty()) {
                target.add(trimmed);
            }
        }
    }

    private static String joinNonBlank(String... values) {
        List<String> parts = new ArrayList<>();
        if (values != null) {
            for (String value : values) {
                if (value != null) {
                    String trimmed = value.trim();
                    if (!trimmed.isEmpty()) {
                        parts.add(trimmed);
                    }
                }
            }
        }
        return String.join(",", parts);
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null) {
                String trimmed = value.trim();
                if (!trimmed.isEmpty()) {
                    return trimmed;
                }
            }
        }
        return values.length > 0 ? values[values.length - 1] : null;
    }

    private static String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        char first = text.charAt(0);
        if (Character.isLowerCase(first)) {
            return Character.toUpperCase(first) + text.substring(1);
        }
        return text;
    }

    @Nullable
    private static String condenseWhitespace(@Nullable String value) {
        if (value == null) {
            return null;
        }
        return value.trim().replaceAll("\\s+", " ");
    }

    @Nullable
    private static String ellipsize(@Nullable String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        String truncated = value.substring(0, maxLength);
        int lastSpace = truncated.lastIndexOf(' ');
        if (lastSpace > 0) {
            truncated = truncated.substring(0, lastSpace);
        }
        return truncated.replaceAll("\\.+$", "").trim() + "…";
    }

    private static final class Pair {
        final double lat;
        final double lon;

        Pair(double lat, double lon) {
            this.lat = lat;
            this.lon = lon;
        }
    }
}
