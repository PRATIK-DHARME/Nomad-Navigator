package com.example.nomadnavigator.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.example.nomadnavigator.data.local.dao.SavedPlaceDao;
import com.example.nomadnavigator.data.local.entity.SavedPlaceEntity;
import com.example.nomadnavigator.data.mapper.PlaceMapper;
import com.example.nomadnavigator.data.mapper.PlaceMapper.WikiEnrichment;
import com.example.nomadnavigator.data.remote.geoapify.GeoapifyPlacesService;
import com.example.nomadnavigator.data.remote.geoapify.dto.GeoapifyPlaceDetailsResponse;
import com.example.nomadnavigator.data.remote.geoapify.dto.GeoapifyPlacesResponse;
import com.example.nomadnavigator.data.remote.overpass.OverpassApiService;
import com.example.nomadnavigator.data.remote.overpass.dto.OverpassResponse;
import com.example.nomadnavigator.data.remote.wikidata.WikidataService;
import com.example.nomadnavigator.data.remote.wikidata.dto.WikidataEntityResponse;
import com.example.nomadnavigator.data.remote.wikipedia.WikipediaMediaService;
import com.example.nomadnavigator.data.remote.wikipedia.WikipediaService;
import com.example.nomadnavigator.data.remote.wikipedia.dto.WikipediaMediaResponse;
import com.example.nomadnavigator.data.remote.wikipedia.dto.WikipediaSummaryResponse;
import com.example.nomadnavigator.domain.model.CategoryType;
import com.example.nomadnavigator.domain.model.Coordinates;
import com.example.nomadnavigator.domain.model.Facility;
import com.example.nomadnavigator.domain.model.Place;
import com.example.nomadnavigator.domain.model.PlaceDetails;
import com.example.nomadnavigator.domain.repository.PlaceRepository;
import com.example.nomadnavigator.domain.util.Result;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.inject.Inject;
import javax.inject.Singleton;

import retrofit2.Call;
import retrofit2.Response;

@Singleton
public class PlaceRepositoryImpl implements PlaceRepository {

    private static final double GEOAPIFY_BASE_MIN_IMPORTANCE = 0.35;
    private static final double GEOAPIFY_BASE_MIN_CONFIDENCE = 0.4;
    private static final double EARTH_RADIUS_METERS = 6_371_000.0;
    private static final int MAX_RESULTS = 20;

    private static final Set<String> PROMINENT_TOURISM_TAGS = new HashSet<>(Arrays.asList(
        "attraction",
        "museum",
        "artwork",
        "gallery",
        "viewpoint",
        "theme_park",
        "heritage",
        "zoo",
        "hotel",
        "hostel",
        "guest_house"
    ));
    private static final Set<String> PROMINENT_AMENITY_TAGS = new HashSet<>(Arrays.asList(
        "restaurant",
        "cafe",
        "bar",
        "pub",
        "food_court",
        "biergarten",
        "hospital",
        "clinic",
        "pharmacy",
        "bank",
        "post_office",
        "toilets"
    ));
    private static final Set<String> PROMINENT_LEISURE_TAGS = new HashSet<>(Arrays.asList(
        "park",
        "nature_reserve",
        "garden",
        "beach_resort"
    ));
    private static final Set<String> PROMINENT_SHOP_TAGS = new HashSet<>(Arrays.asList(
        "mall",
        "department_store",
        "supermarket",
        "marketplace"
    ));
    private static final Set<String> PROMINENT_NATURAL_TAGS = new HashSet<>(Arrays.asList(
        "wood",
        "peak",
        "spring",
        "waterfall",
        "cave_entrance"
    ));

    private final GeoapifyPlacesService geoapifyService;
    private final OverpassApiService overpassApiService;
    private final WikidataService wikidataService;
    private final WikipediaService wikipediaService;
    private final WikipediaMediaService wikipediaMediaService;
    private final SavedPlaceDao savedPlaceDao;
    private final String geoapifyApiKey;

    @Inject
    public PlaceRepositoryImpl(
        GeoapifyPlacesService geoapifyService,
        OverpassApiService overpassApiService,
        WikidataService wikidataService,
        WikipediaService wikipediaService,
        WikipediaMediaService wikipediaMediaService,
        SavedPlaceDao savedPlaceDao,
        String geoapifyApiKey
    ) {
        this.geoapifyService = geoapifyService;
        this.overpassApiService = overpassApiService;
        this.wikidataService = wikidataService;
        this.wikipediaService = wikipediaService;
        this.wikipediaMediaService = wikipediaMediaService;
        this.savedPlaceDao = savedPlaceDao;
        this.geoapifyApiKey = geoapifyApiKey;
    }

    @Override
    public Result<List<Place>> fetchNearbyPlaces(Coordinates coordinates, CategoryType category, int radiusMeters) {
        if (geoapifyApiKey == null || geoapifyApiKey.trim().isEmpty()) {
            return Result.failure(new IllegalStateException("Missing Geoapify API key"));
        }
        try {
            List<Place> results = fetchPlacesInternal(coordinates, category, radiusMeters);
            return Result.success(results);
        } catch (Exception e) {
            return Result.failure(e);
        }
    }

    @Override
    public Result<PlaceDetails> fetchPlaceDetails(String xid) {
        try {
            PlaceDetails details = fetchPlaceDetailsInternal(xid);
            return Result.success(details);
        } catch (Exception e) {
            return Result.failure(e);
        }
    }

    @Override
    public LiveData<List<Place>> observeSavedPlaces() {
        return Transformations.map(savedPlaceDao.observeSavedPlaces(), entities -> {
            if (entities == null) {
                return Collections.emptyList();
            }
            List<Place> mapped = new ArrayList<>(entities.size());
            for (SavedPlaceEntity entity : entities) {
                mapped.add(PlaceMapper.mapSavedEntityToPlace(entity));
            }
            return mapped;
        });
    }

    @Override
    public Result<Boolean> toggleSaved(PlaceDetails place) {
        try {
            SavedPlaceEntity existing = savedPlaceDao.getSavedPlace(place.getXid());
            if (existing == null) {
                savedPlaceDao.upsert(PlaceMapper.mapDetailsToEntity(place));
                return Result.success(true);
            } else {
                savedPlaceDao.delete(existing);
                return Result.success(false);
            }
        } catch (Exception e) {
            return Result.failure(e);
        }
    }

    @Override
    public boolean isSaved(String xid) throws Exception {
        return savedPlaceDao.getSavedPlace(xid) != null;
    }

    @Override
    public Result<List<Facility>> fetchNearbyToilets(Coordinates coordinates, int radiusMeters) {
        try {
            String query = buildToiletOverpassQuery(coordinates, radiusMeters);
            OverpassResponse response;
            try {
                response = execute(overpassApiService.query(query));
            } catch (Exception e) {
                throw mapOverpassException(e);
            }
            List<Facility> facilities = new ArrayList<>();
            if (response != null) {
                for (OverpassResponse.Element element : response.getElements()) {
                    Facility facility = PlaceMapper.mapOverpassFacility(element);
                    if (facility != null) {
                        facilities.add(facility);
                    }
                }
            }
            Map<String, Facility> unique = new LinkedHashMap<>();
            for (Facility facility : facilities) {
                unique.put(facility.getId(), facility);
            }
            return Result.success(new ArrayList<>(unique.values()));
        } catch (Exception e) {
            return Result.failure(e);
        }
    }

    private List<Place> fetchPlacesInternal(Coordinates coordinates, CategoryType category, int radiusMeters) throws Exception {
        Threshold thresholds = geoapifyThresholdsFor(category);
        List<Candidate> primaryCandidates = new ArrayList<>();
        try {
            Response<GeoapifyPlacesResponse> response = geoapifyService
                .getPlaces(
                    geoapifyCategoriesFor(category),
                    String.format(Locale.US, "circle:%f,%f,%d", coordinates.getLongitude(), coordinates.getLatitude(), radiusMeters),
                    String.format(Locale.US, "proximity:%f,%f", coordinates.getLongitude(), coordinates.getLatitude()),
                    50,
                    "en",
                    geoapifyApiKey
                )
                .execute();
            if (response.isSuccessful() && response.body() != null) {
                for (GeoapifyPlacesResponse.Feature feature : response.body().getFeatures()) {
                    GeoapifyPlacesResponse.Properties props = feature.getProperties();
                    double importance = props != null && props.getRank() != null && props.getRank().getImportance() != null
                        ? props.getRank().getImportance() : 0.0;
                    double confidence = props != null && props.getRank() != null && props.getRank().getConfidence() != null
                        ? props.getRank().getConfidence() : 0.0;
                    if (importance < thresholds.importance && confidence < thresholds.confidence) {
                        continue;
                    }
                    Place place = PlaceMapper.mapGeoapifyPlace(feature);
                    if (place == null) {
                        continue;
                    }
                    String adjustedName = place.getName().equalsIgnoreCase("Unnamed place")
                        ? fallbackNameFromCategories(place.getCategoryKinds())
                        : place.getName();
                    Double distanceMeters = props != null ? props.getDistance() : null;
                    if (distanceMeters == null) {
                        distanceMeters = haversineDistanceMeters(
                            coordinates.getLatitude(),
                            coordinates.getLongitude(),
                            place.getCoordinates().getLatitude(),
                            place.getCoordinates().getLongitude()
                        );
                    }
                    Place adjusted = new Place(
                        place.getId(),
                        place.getXid(),
                        adjustedName,
                        place.getCategoryKinds(),
                        place.getCoordinates(),
                        distanceMeters,
                        place.getDescription()
                    );
                    primaryCandidates.add(new Candidate(adjusted, Math.max(importance, confidence)));
                }
            } else if (response != null && response.code() == 400) {
                // ignore - Geoapify returns 400 when there are no matches
            } else {
                throw httpException("Geoapify", response);
            }
        } catch (IOException io) {
            throw io;
        }

        List<Place> primary = deduplicateAndLimit(primaryCandidates);
        if (!primary.isEmpty()) {
            return primary;
        }

        String overpassQuery = buildOverpassQuery(coordinates, radiusMeters, category);
        OverpassResponse overpassResponse;
        try {
            overpassResponse = execute(overpassApiService.query(overpassQuery));
        } catch (Exception e) {
            throw mapOverpassException(e);
        }
        if (overpassResponse == null) {
            return Collections.emptyList();
        }
        List<Place> fallbackPlaces = new ArrayList<>();
        for (OverpassResponse.Element element : overpassResponse.getElements()) {
            if (!isProminentOverpass(element.getTags())) {
                continue;
            }
            Place place = PlaceMapper.mapOverpassPlace(element);
            if (place == null) {
                continue;
            }
            String adjustedName = place.getName().equalsIgnoreCase("Unnamed place")
                ? fallbackNameFromCategories(place.getCategoryKinds())
                : place.getName();
            double distanceMeters = haversineDistanceMeters(
                coordinates.getLatitude(),
                coordinates.getLongitude(),
                place.getCoordinates().getLatitude(),
                place.getCoordinates().getLongitude()
            );
            Place adjusted = new Place(
                place.getId(),
                place.getXid(),
                adjustedName,
                place.getCategoryKinds(),
                place.getCoordinates(),
                distanceMeters,
                place.getDescription()
            );
            fallbackPlaces.add(adjusted);
        }
        Map<String, Place> unique = new LinkedHashMap<>();
        for (Place place : fallbackPlaces) {
            unique.put(place.getId(), place);
        }
        List<Place> deduped = new ArrayList<>(unique.values());
        deduped.sort((a, b) -> {
            double da = a.getDistanceMeters() != null ? a.getDistanceMeters() : Double.MAX_VALUE;
            double db = b.getDistanceMeters() != null ? b.getDistanceMeters() : Double.MAX_VALUE;
            return Double.compare(da, db);
        });
        if (deduped.size() > MAX_RESULTS) {
            return new ArrayList<>(deduped.subList(0, MAX_RESULTS));
        }
        return deduped;
    }

    private PlaceDetails fetchPlaceDetailsInternal(String xid) throws Exception {
        if (xid.startsWith(PlaceMapper.GEOAPIFY_PREFIX)) {
            return fetchGeoapifyDetails(xid.substring(PlaceMapper.GEOAPIFY_PREFIX.length()));
        }
        if (xid.startsWith(PlaceMapper.OVERPASS_PREFIX)) {
            return fetchOverpassDetails(xid.substring(PlaceMapper.OVERPASS_PREFIX.length()));
        }
        SavedPlaceEntity entity = savedPlaceDao.getSavedPlace(xid);
        if (entity != null) {
            return PlaceMapper.mapSavedEntityToDetails(entity);
        }
        throw new IllegalArgumentException("Unknown place id: " + xid);
    }

    private PlaceDetails fetchGeoapifyDetails(String placeId) throws Exception {
        if (geoapifyApiKey == null || geoapifyApiKey.trim().isEmpty()) {
            throw new IllegalStateException("Missing Geoapify API key");
        }
        Response<GeoapifyPlaceDetailsResponse> response = geoapifyService
            .getPlaceDetails(placeId, "en", geoapifyApiKey)
            .execute();
        if (!response.isSuccessful() || response.body() == null) {
            throw httpException("Geoapify", response);
        }
        List<GeoapifyPlaceDetailsResponse.Feature> features = response.body().getFeatures();
        if (features.isEmpty()) {
            throw new IllegalStateException("Geoapify returned no details for " + placeId);
        }
        GeoapifyPlaceDetailsResponse.Feature feature = features.get(0);
        GeoapifyPlacesResponse.Datasource.Raw raw = feature.getProperties() != null && feature.getProperties().getDatasource() != null
            ? feature.getProperties().getDatasource().getRaw()
            : null;
        WikiEnrichment enrichment = fetchWikiEnrichment(
            raw != null ? raw.getWikidataId() : null,
            raw != null ? raw.getWikipediaSlug() : null,
            feature.getProperties().getName()
        );
        return PlaceMapper.mapGeoapifyDetails(feature, enrichment);
    }

    private PlaceDetails fetchOverpassDetails(String encodedId) throws Exception {
        String[] parts = encodedId.split(":", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid overpass id: " + encodedId);
        }
        String type = parts[0];
        String id = parts[1];
        String query = buildOverpassDetailsQuery(type, id);
        OverpassResponse response;
        try {
            response = execute(overpassApiService.query(query));
        } catch (Exception e) {
            throw mapOverpassException(e);
        }
        if (response == null || response.getElements().isEmpty()) {
            throw new IllegalStateException("Overpass returned no element for " + encodedId);
        }
        OverpassResponse.Element element = response.getElements().get(0);
        Place place = PlaceMapper.mapOverpassPlace(element);
        if (place == null) {
            throw new IllegalStateException("Overpass element missing coordinates for " + encodedId);
        }
        WikiEnrichment enrichment = fetchWikiEnrichment(
            element.getTags().get("wikidata"),
            element.getTags().get("wikipedia"),
            place.getName()
        );
        String address = buildAddressFromTags(element.getTags());
        return new PlaceDetails(
            PlaceMapper.OVERPASS_PREFIX + type + ":" + id,
            place.getName(),
            enrichment != null ? ellipsize(condenseWhitespace(enrichment.getSummary()), 240) : null,
            enrichment != null ? condenseWhitespace(enrichment.getDescription()) : null,
            address,
            enrichment != null && !enrichment.getImageUrls().isEmpty() ? enrichment.getImageUrls().get(0) : null,
            enrichment != null ? new ArrayList<>(enrichment.getImageUrls()) : Collections.emptyList(),
            place.getCoordinates()
        );
    }

    @Nullable
    private WikiEnrichment fetchWikiEnrichment(@Nullable String wikidataId, @Nullable String wikipediaSlug, @Nullable String fallbackTitle) {
        String wikiId = wikidataId != null && !wikidataId.trim().isEmpty() ? wikidataId : null;
        String slug = null;
        if (wikipediaSlug != null && !wikipediaSlug.trim().isEmpty()) {
            int colonIndex = wikipediaSlug.indexOf(':');
            slug = colonIndex >= 0 ? wikipediaSlug.substring(colonIndex + 1) : wikipediaSlug;
        }

        String titleFromWikidata = null;
        if (wikiId != null) {
            try {
                Response<WikidataEntityResponse> response = wikidataService.getEntity(wikiId).execute();
                if (response.isSuccessful() && response.body() != null) {
                    WikidataEntityResponse.Entity entity = response.body().getEntities().get(wikiId);
                    if (entity != null && entity.getSitelinks().get("enwiki") != null) {
                        titleFromWikidata = entity.getSitelinks().get("enwiki").getTitle();
                    }
                }
            } catch (Exception ignored) {
                // best effort
            }
        }

        String title = firstNonBlank(titleFromWikidata, slug, fallbackTitle);
        if (title == null) {
            return null;
        }
        String encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8);
        WikipediaSummaryResponse summaryResponse;
        try {
            Response<WikipediaSummaryResponse> response = wikipediaService.getPageSummary(encodedTitle).execute();
            summaryResponse = response.isSuccessful() ? response.body() : null;
        } catch (Exception e) {
            summaryResponse = null;
        }
        if (summaryResponse == null) {
            return new WikiEnrichment(fallbackTitle, null, Collections.emptyList());
        }
        String cleanSummary = condenseWhitespace(summaryResponse.getExtract());
        String description = condenseWhitespace(summaryResponse.getDescription());
        List<String> images = new ArrayList<>();
        try {
            Response<WikipediaMediaResponse> response = wikipediaMediaService.getMediaList(encodedTitle).execute();
            if (response.isSuccessful() && response.body() != null) {
                for (WikipediaMediaResponse.Item item : response.body().getItems()) {
                    if (item.getType() != null && item.getType().equalsIgnoreCase("image")) {
                        if (item.getOriginal() != null && item.getOriginal().getSource() != null) {
                            images.add(item.getOriginal().getSource());
                        } else if (item.getThumbnail() != null && item.getThumbnail().getSource() != null) {
                            images.add(item.getThumbnail().getSource());
                        }
                        if (images.size() >= 2) {
                            break;
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            // ignore media failures
        }
        if (images.isEmpty() && summaryResponse.getThumbnail() != null && summaryResponse.getThumbnail().getSource() != null) {
            images.add(summaryResponse.getThumbnail().getSource());
        }
        return new WikiEnrichment(
            cleanSummary != null ? cleanSummary : fallbackTitle,
            description,
            images
        );
    }

    private boolean isProminentOverpass(Map<String, String> tags) {
        if (tags == null || tags.isEmpty()) {
            return false;
        }
        String tourism = tags.get("tourism");
        if (tourism != null && PROMINENT_TOURISM_TAGS.contains(tourism)) {
            return true;
        }
        String amenity = tags.get("amenity");
        if (amenity != null && PROMINENT_AMENITY_TAGS.contains(amenity)) {
            return true;
        }
        String leisure = tags.get("leisure");
        if (leisure != null && PROMINENT_LEISURE_TAGS.contains(leisure)) {
            return true;
        }
        String shop = tags.get("shop");
        if (shop != null && PROMINENT_SHOP_TAGS.contains(shop)) {
            return true;
        }
        String natural = tags.get("natural");
        if (natural != null && PROMINENT_NATURAL_TAGS.contains(natural)) {
            return true;
        }
        if (tags.containsKey("wikidata") || tags.containsKey("wikipedia")) {
            return true;
        }
        String heritage = tags.get("heritage");
        return heritage != null && !heritage.trim().isEmpty();
    }

    private Threshold geoapifyThresholdsFor(CategoryType category) {
        switch (category) {
            case HOTELS:
                return new Threshold(0.2, 0.25);
            case ESSENTIALS:
                return new Threshold(0.25, 0.3);
            case PUBLIC_TOILETS:
                return new Threshold(0.2, 0.2);
            default:
                return new Threshold(GEOAPIFY_BASE_MIN_IMPORTANCE, GEOAPIFY_BASE_MIN_CONFIDENCE);
        }
    }

    private String geoapifyCategoriesFor(CategoryType category) {
        switch (category) {
            case ATTRACTIONS:
                return "tourism.sights,tourism.attraction,entertainment.museum";
            case FOOD:
                return "catering.restaurant,catering.cafe,catering.fast_food";
            case HOTELS:
                return "accommodation.hotel,accommodation.hostel";
            case NATURE:
                return "entertainment.nature,leisure.park,natural.springs";
            case NIGHTLIFE:
                return "entertainment.nightclub,catering.bar";
            case SHOPPING:
                return "commercial.shopping_mall,commercial.department_store,commercial.supermarket";
            case ESSENTIALS:
                return "service.hospital,service.pharmacy,service.bank,service.post";
            case PUBLIC_TOILETS:
                return "service.public_service,service.restroom,amenity.toilets";
            default:
                return category.getKinds();
        }
    }

    private String buildOverpassQuery(Coordinates coordinates, int radius, CategoryType category) {
        Map<String, List<String>> tags = new HashMap<>();
        switch (category) {
            case ATTRACTIONS:
                tags.put("tourism", Arrays.asList("attraction", "museum", "artwork"));
                break;
            case FOOD:
                tags.put("amenity", Arrays.asList("restaurant", "cafe", "fast_food", "bar"));
                break;
            case HOTELS:
                tags.put("tourism", Arrays.asList("hotel", "hostel", "guest_house"));
                break;
            case NATURE:
                tags.put("leisure", Arrays.asList("park", "nature_reserve"));
                tags.put("natural", Arrays.asList("wood", "peak"));
                break;
            case NIGHTLIFE:
                tags.put("amenity", Arrays.asList("bar", "pub"));
                tags.put("leisure", Collections.singletonList("nightclub"));
                break;
            case SHOPPING:
                tags.put("shop", Arrays.asList("mall", "supermarket", "convenience"));
                break;
            case ESSENTIALS:
                tags.put("amenity", Arrays.asList("hospital", "pharmacy", "bank", "post_office"));
                break;
            case PUBLIC_TOILETS:
                tags.put("amenity", Collections.singletonList("toilets"));
                break;
        }
        return buildOverpassQueryFromTags(coordinates, radius, tags);
    }

    private String buildToiletOverpassQuery(Coordinates coordinates, int radius) {
        return String.format(Locale.US,
            "[out:json][timeout:25];\n(\n  node[\"amenity\"=\"toilets\"](around:%d,%f,%f);\n  way[\"amenity\"=\"toilets\"](around:%d,%f,%f);\n);\nout center;",
            radius,
            coordinates.getLatitude(),
            coordinates.getLongitude(),
            radius,
            coordinates.getLatitude(),
            coordinates.getLongitude()
        );
    }

    private String buildOverpassDetailsQuery(String type, String id) {
        String selector;
        switch (type) {
            case "node":
                selector = "node(" + id + ");";
                break;
            case "way":
                selector = "way(" + id + ");";
                break;
            case "relation":
                selector = "relation(" + id + ");";
                break;
            default:
                throw new IllegalArgumentException("Unsupported Overpass type: " + type);
        }
        String outModifier = type.equals("node") ? "out;" : "out center;";
        return String.format(Locale.US,
            "[out:json][timeout:25];\n%s\n%s",
            selector,
            outModifier
        );
    }

    private String buildOverpassQueryFromTags(Coordinates coordinates, int radius, Map<String, List<String>> tags) {
        StringBuilder builder = new StringBuilder();
        builder.append("[out:json][timeout:25];\n(");
        for (Map.Entry<String, List<String>> entry : tags.entrySet()) {
            String key = entry.getKey();
            for (String value : entry.getValue()) {
                builder.append(String.format(Locale.US,
                    "\n  node[\"%s\"=\"%s\"](around:%d,%f,%f);",
                    key,
                    value,
                    radius,
                    coordinates.getLatitude(),
                    coordinates.getLongitude()
                ));
                builder.append(String.format(Locale.US,
                    "\n  way[\"%s\"=\"%s\"](around:%d,%f,%f);",
                    key,
                    value,
                    radius,
                    coordinates.getLatitude(),
                    coordinates.getLongitude()
                ));
            }
        }
        builder.append("\n);\nout center;");
        return builder.toString();
    }

    @Nullable
    private String buildAddressFromTags(Map<String, String> tags) {
        List<String> parts = new ArrayList<>();
        addIfNotBlank(parts, tags.get("addr:housenumber"));
        addIfNotBlank(parts, tags.get("addr:street"));
        addIfNotBlank(parts, tags.get("addr:city"));
        addIfNotBlank(parts, tags.get("addr:state"));
        addIfNotBlank(parts, tags.get("addr:country"));
        return parts.isEmpty() ? null : String.join(", ", parts);
    }

    private void addIfNotBlank(List<String> target, @Nullable String value) {
        if (value != null) {
            String trimmed = value.trim();
            if (!trimmed.isEmpty()) {
                target.add(trimmed);
            }
        }
    }

    private double haversineDistanceMeters(double lat1, double lon1, double lat2, double lon2) {
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
            + Math.cos(lat1Rad) * Math.cos(lat2Rad) * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_METERS * c;
    }

    private List<Place> deduplicateAndLimit(List<Candidate> candidates) {
        candidates.sort((a, b) -> {
            int scoreCompare = Double.compare(b.score, a.score);
            if (scoreCompare != 0) {
                return scoreCompare;
            }
            double da = a.place.getDistanceMeters() != null ? a.place.getDistanceMeters() : Double.MAX_VALUE;
            double db = b.place.getDistanceMeters() != null ? b.place.getDistanceMeters() : Double.MAX_VALUE;
            return Double.compare(da, db);
        });
        Map<String, Place> unique = new LinkedHashMap<>();
        for (Candidate candidate : candidates) {
            unique.put(candidate.place.getId(), candidate.place);
            if (unique.size() == MAX_RESULTS) {
                break;
            }
        }
        return new ArrayList<>(unique.values());
    }

    private String fallbackNameFromCategories(String categoryKinds) {
        if (categoryKinds == null || categoryKinds.trim().isEmpty()) {
            return "Point of Interest";
        }
        String primary = categoryKinds.split(",")[0].trim();
        if (primary.isEmpty()) {
            return "Point of Interest";
        }
        String label = primary.substring(primary.lastIndexOf('.') + 1).replace('_', ' ').trim();
        if (label.isEmpty()) {
            return "Point of Interest";
        }
        char first = label.charAt(0);
        if (Character.isLowerCase(first)) {
            return Character.toUpperCase(first) + label.substring(1);
        }
        return label;
    }

    private <T> T execute(Call<T> call) throws IOException {
        Response<T> response = call.execute();
        if (response.isSuccessful()) {
            return response.body();
        }
        throw httpException(call.request().url().toString(), response);
    }

    private RuntimeException httpException(String source, @Nullable Response<?> response) {
        String message;
        if (response == null) {
            message = source + " request failed";
        } else {
            message = source + " request failed with " + response.code();
            if (response.errorBody() != null) {
                try {
                    message += ": " + response.errorBody().string();
                } catch (IOException ignored) {
                }
            }
        }
        return new RuntimeException(message);
    }

    private Exception mapOverpassException(Exception exception) {
        if (exception == null) {
            return new IllegalStateException("OpenStreetMap servers are busy right now. Please try again in a moment.");
        }
        String message = exception.getMessage();
        if (message != null) {
            String normalized = message.toLowerCase(Locale.US);
            if (normalized.contains("dispatcher_client::request")
                || normalized.contains("timeout") && normalized.contains("overpass")
                || normalized.contains(" 504")) {
                return new IllegalStateException("OpenStreetMap servers are busy right now. Please try again in a moment.");
            }
        }
        return exception;
    }

    private String firstNonBlank(String... values) {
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
        return null;
    }

    @Nullable
    private String condenseWhitespace(@Nullable String value) {
        if (value == null) {
            return null;
        }
        return value.trim().replaceAll("\\s+", " ");
    }

    @Nullable
    private String ellipsize(@Nullable String value, int maxLength) {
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

    private static final class Candidate {
        final Place place;
        final double score;

        Candidate(Place place, double score) {
            this.place = place;
            this.score = score;
        }
    }

    private static final class Threshold {
        final double importance;
        final double confidence;

        Threshold(double importance, double confidence) {
            this.importance = importance;
            this.confidence = confidence;
        }
    }
}
