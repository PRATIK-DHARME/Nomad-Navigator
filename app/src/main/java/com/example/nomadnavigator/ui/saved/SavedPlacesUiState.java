package com.example.nomadnavigator.ui.saved;

import com.example.nomadnavigator.ui.home.PlaceUiModel;

import java.util.Collections;
import java.util.List;

public class SavedPlacesUiState {

    public final boolean isLoading;
    public final List<PlaceUiModel> places;

    private SavedPlacesUiState(boolean isLoading, List<PlaceUiModel> places) {
        this.isLoading = isLoading;
        this.places = places;
    }

    public static SavedPlacesUiState initial() {
        return new SavedPlacesUiState(true, Collections.emptyList());
    }

    public static SavedPlacesUiState loading() {
        return new SavedPlacesUiState(true, Collections.emptyList());
    }

    public static SavedPlacesUiState content(List<PlaceUiModel> places) {
        return new SavedPlacesUiState(false, places != null ? places : Collections.emptyList());
    }
}
