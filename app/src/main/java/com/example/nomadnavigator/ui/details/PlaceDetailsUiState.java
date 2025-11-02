package com.example.nomadnavigator.ui.details;

import androidx.annotation.Nullable;

import com.example.nomadnavigator.domain.model.Coordinates;
import com.example.nomadnavigator.domain.model.PlaceDetails;

public class PlaceDetailsUiState {

    public final boolean isLoading;
    @Nullable
    public final String errorMessage;
    @Nullable
    public final PlaceDetails place;
    public final boolean isSaved;
    @Nullable
    public final Coordinates userCoordinates;
    @Nullable
    public final Double distanceMeters;

    private PlaceDetailsUiState(Builder builder) {
        this.isLoading = builder.isLoading;
        this.errorMessage = builder.errorMessage;
        this.place = builder.place;
        this.isSaved = builder.isSaved;
        this.userCoordinates = builder.userCoordinates;
        this.distanceMeters = builder.distanceMeters;
    }

    public static PlaceDetailsUiState initial() {
        return new Builder()
            .setIsLoading(true)
            .setErrorMessage(null)
            .setPlace(null)
            .setIsSaved(false)
            .setUserCoordinates(null)
            .setDistanceMeters(null)
            .build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static Builder builder(PlaceDetailsUiState copy) {
        return new Builder(copy);
    }

    public static final class Builder {
        private boolean isLoading = true;
        private String errorMessage;
        private PlaceDetails place;
        private boolean isSaved;
        private Coordinates userCoordinates;
        private Double distanceMeters;

        public Builder() {
        }

        public Builder(PlaceDetailsUiState copy) {
            this.isLoading = copy.isLoading;
            this.errorMessage = copy.errorMessage;
            this.place = copy.place;
            this.isSaved = copy.isSaved;
            this.userCoordinates = copy.userCoordinates;
            this.distanceMeters = copy.distanceMeters;
        }

        public Builder setIsLoading(boolean isLoading) {
            this.isLoading = isLoading;
            return this;
        }

        public Builder setErrorMessage(@Nullable String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }

        public Builder setPlace(@Nullable PlaceDetails place) {
            this.place = place;
            return this;
        }

        public Builder setIsSaved(boolean isSaved) {
            this.isSaved = isSaved;
            return this;
        }

        public Builder setUserCoordinates(@Nullable Coordinates userCoordinates) {
            this.userCoordinates = userCoordinates;
            return this;
        }

        public Builder setDistanceMeters(@Nullable Double distanceMeters) {
            this.distanceMeters = distanceMeters;
            return this;
        }

        public PlaceDetailsUiState build() {
            return new PlaceDetailsUiState(this);
        }
    }
}
