package com.example.nomadnavigator.ui.home;

import androidx.annotation.Nullable;

import com.example.nomadnavigator.domain.model.Place;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PlaceUiModel {

    private final String id;
    @Nullable
    private final String xid;
    private final String name;
    private final String distanceText;
    private final String badge;
    @Nullable
    private final String description;

    public PlaceUiModel(String id, @Nullable String xid, String name, String distanceText, String badge, @Nullable String description) {
        this.id = id;
        this.xid = xid;
        this.name = name;
        this.distanceText = distanceText;
        this.badge = badge;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    @Nullable
    public String getXid() {
        return xid;
    }

    public String getName() {
        return name;
    }

    public String getDistanceText() {
        return distanceText;
    }

    public String getBadge() {
        return badge;
    }

    @Nullable
    public String getDescription() {
        return description;
    }

    public static PlaceUiModel fromPlace(Place place) {
        String distanceText;
        Double distance = place.getDistanceMeters();
        if (distance == null) {
            distanceText = "—";
        } else if (distance >= 1000) {
            distanceText = String.format("%.1f km", distance / 1000.0);
        } else {
            distanceText = String.format("%.0f m", distance);
        }

        String badge = "";
        String kinds = place.getCategoryKinds();
        if (kinds != null && !kinds.isEmpty()) {
            String[] parts = kinds.split(",");
            if (parts.length > 0) {
                String first = parts[0];
                int dot = first.lastIndexOf('.');
                if (dot >= 0 && dot < first.length() - 1) {
                    first = first.substring(dot + 1);
                }
                badge = capitalize(first.replace('_', ' '));
            }
        }

        String description = sanitizeDescription(place.getDescription());
        if (description == null) {
            description = buildFallbackDescription(place.getCategoryKinds());
        }
        if (description == null) {
            description = "Tap to explore details.";
        }
        description = shorten(description, 160);

        return new PlaceUiModel(
            place.getId(),
            place.getXid(),
            place.getName(),
            distanceText,
            badge,
            description
        );
    }

    private static String capitalize(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        char first = value.charAt(0);
        if (Character.isLowerCase(first)) {
            return Character.toUpperCase(first) + value.substring(1);
        }
        return value;
    }

    private static String sanitizeDescription(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.replaceAll("\\s+", " ").trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private static String buildFallbackDescription(String kinds) {
        List<String> friendlyKinds = extractFriendlyKinds(kinds);
        if (friendlyKinds.isEmpty()) {
            return null;
        }
        if (friendlyKinds.size() == 1) {
            return String.format(Locale.getDefault(), "Category: %s", friendlyKinds.get(0));
        }
        return String.format(Locale.getDefault(), "Categories: %s and %s", friendlyKinds.get(0), friendlyKinds.get(1));
    }

    private static List<String> extractFriendlyKinds(String kinds) {
        List<String> friendly = new ArrayList<>();
        if (kinds == null || kinds.trim().isEmpty()) {
            return friendly;
        }
        String[] parts = kinds.split(",");
        for (String part : parts) {
            if (part == null) {
                continue;
            }
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            int dot = trimmed.lastIndexOf('.');
            if (dot >= 0 && dot < trimmed.length() - 1) {
                trimmed = trimmed.substring(dot + 1);
            }
            trimmed = trimmed.replace('_', ' ');
            trimmed = capitalize(trimmed);
            if (!trimmed.isEmpty()) {
                friendly.add(trimmed);
            }
            if (friendly.size() == 2) {
                break;
            }
        }
        return friendly;
    }

    private static String shorten(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        int limit = Math.max(0, maxLength - 3);
        int cut = text.lastIndexOf(' ', limit);
        if (cut <= 0) {
            cut = limit;
        }
        return text.substring(0, cut).trim() + "...";
    }
}
