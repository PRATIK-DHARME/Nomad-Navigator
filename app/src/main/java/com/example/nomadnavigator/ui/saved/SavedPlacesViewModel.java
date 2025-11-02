package com.example.nomadnavigator.ui.saved;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.example.nomadnavigator.domain.model.Place;
import com.example.nomadnavigator.domain.usecase.ObserveSavedPlacesUseCase;
import com.example.nomadnavigator.ui.home.PlaceUiModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class SavedPlacesViewModel extends ViewModel {

    private final MediatorLiveData<SavedPlacesUiState> state = new MediatorLiveData<>();

    @Inject
    public SavedPlacesViewModel(@NonNull ObserveSavedPlacesUseCase observeSavedPlacesUseCase) {
        state.setValue(SavedPlacesUiState.loading());
        LiveData<List<Place>> source = observeSavedPlacesUseCase.execute();
        state.addSource(source, places -> {
            List<PlaceUiModel> uiModels = toUiModels(places);
            state.setValue(SavedPlacesUiState.content(uiModels));
        });
    }

    public LiveData<SavedPlacesUiState> getState() {
        return state;
    }

    private List<PlaceUiModel> toUiModels(List<Place> places) {
        if (places == null || places.isEmpty()) {
            return Collections.emptyList();
        }
        List<PlaceUiModel> models = new ArrayList<>(places.size());
        for (Place place : places) {
            models.add(PlaceUiModel.fromPlace(place));
        }
        return Collections.unmodifiableList(models);
    }
}
