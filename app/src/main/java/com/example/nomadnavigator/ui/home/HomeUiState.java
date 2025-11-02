package com.example.nomadnavigator.ui.home;

import com.example.nomadnavigator.domain.model.CategoryType;
import com.example.nomadnavigator.domain.model.Coordinates;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public class HomeUiState {

    public final boolean isLoading;
    public final String errorMessage;
    public final CategoryType currentCategory;
    public final int radiusMeters;
    public final List<PlaceUiModel> places;
    public final Set<String> savedIds;
    public final boolean hasLocationPermission;
    public final boolean locationServicesDisabled;
    public final boolean apiKeyMissing;
    public final String searchQuery;
    public final boolean searchActive;
    public final List<PlaceUiModel> filteredPlaces;
    public final Coordinates userCoordinates;
    public final int currentPage;
    public final int pageSize;

    private HomeUiState(Builder builder) {
        this.isLoading = builder.isLoading;
        this.errorMessage = builder.errorMessage;
        this.currentCategory = builder.currentCategory;
        this.radiusMeters = builder.radiusMeters;
        this.places = builder.places;
        this.savedIds = builder.savedIds;
        this.hasLocationPermission = builder.hasLocationPermission;
        this.locationServicesDisabled = builder.locationServicesDisabled;
        this.apiKeyMissing = builder.apiKeyMissing;
        this.searchQuery = builder.searchQuery;
        this.searchActive = builder.searchActive;
        this.filteredPlaces = builder.filteredPlaces;
        this.userCoordinates = builder.userCoordinates;
        this.currentPage = builder.currentPage;
        this.pageSize = builder.pageSize;
    }

    public static HomeUiState initial() {
        return new Builder()
            .setIsLoading(false)
            .setErrorMessage(null)
            .setCurrentCategory(CategoryType.ATTRACTIONS)
            .setRadiusMeters(7000)
            .setPlaces(Collections.emptyList())
            .setSavedIds(Collections.emptySet())
            .setHasLocationPermission(true)
            .setLocationServicesDisabled(false)
            .setApiKeyMissing(false)
            .setSearchQuery("")
            .setSearchActive(false)
            .setFilteredPlaces(Collections.emptyList())
            .setUserCoordinates(null)
            .setCurrentPage(1)
            .setPageSize(10)
            .build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static Builder builder(HomeUiState state) {
        return new Builder(state);
    }

    public static final class Builder {
        private boolean isLoading;
        private String errorMessage;
        private CategoryType currentCategory = CategoryType.ATTRACTIONS;
    private int radiusMeters = 7000;
        private List<PlaceUiModel> places = Collections.emptyList();
        private Set<String> savedIds = Collections.emptySet();
        private boolean hasLocationPermission = true;
        private boolean locationServicesDisabled;
        private boolean apiKeyMissing;
        private String searchQuery = "";
        private boolean searchActive;
        private List<PlaceUiModel> filteredPlaces = Collections.emptyList();
        private Coordinates userCoordinates;
        private int currentPage = 1;
        private int pageSize = 10;

        public Builder() {
        }

        public Builder(HomeUiState copy) {
            this.isLoading = copy.isLoading;
            this.errorMessage = copy.errorMessage;
            this.currentCategory = copy.currentCategory;
            this.radiusMeters = copy.radiusMeters;
            this.places = copy.places;
            this.savedIds = copy.savedIds;
            this.hasLocationPermission = copy.hasLocationPermission;
            this.locationServicesDisabled = copy.locationServicesDisabled;
            this.apiKeyMissing = copy.apiKeyMissing;
            this.searchQuery = copy.searchQuery;
            this.searchActive = copy.searchActive;
            this.filteredPlaces = copy.filteredPlaces;
            this.userCoordinates = copy.userCoordinates;
            this.currentPage = copy.currentPage;
            this.pageSize = copy.pageSize;
        }

        public Builder setIsLoading(boolean isLoading) {
            this.isLoading = isLoading;
            return this;
        }

        public Builder setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }

        public Builder setCurrentCategory(CategoryType currentCategory) {
            this.currentCategory = currentCategory;
            return this;
        }

        public Builder setRadiusMeters(int radiusMeters) {
            this.radiusMeters = radiusMeters;
            return this;
        }

        public Builder setPlaces(List<PlaceUiModel> places) {
            this.places = places;
            return this;
        }

        public Builder setSavedIds(Set<String> savedIds) {
            this.savedIds = savedIds;
            return this;
        }

        public Builder setHasLocationPermission(boolean hasLocationPermission) {
            this.hasLocationPermission = hasLocationPermission;
            return this;
        }

        public Builder setLocationServicesDisabled(boolean locationServicesDisabled) {
            this.locationServicesDisabled = locationServicesDisabled;
            return this;
        }

        public Builder setApiKeyMissing(boolean apiKeyMissing) {
            this.apiKeyMissing = apiKeyMissing;
            return this;
        }

        public Builder setSearchQuery(String searchQuery) {
            this.searchQuery = searchQuery;
            return this;
        }

        public Builder setSearchActive(boolean searchActive) {
            this.searchActive = searchActive;
            return this;
        }

        public Builder setFilteredPlaces(List<PlaceUiModel> filteredPlaces) {
            this.filteredPlaces = filteredPlaces;
            return this;
        }

        public Builder setUserCoordinates(Coordinates userCoordinates) {
            this.userCoordinates = userCoordinates;
            return this;
        }

        public Builder setCurrentPage(int currentPage) {
            this.currentPage = currentPage;
            return this;
        }

        public Builder setPageSize(int pageSize) {
            this.pageSize = pageSize;
            return this;
        }

        public HomeUiState build() {
            return new HomeUiState(this);
        }
    }
}
