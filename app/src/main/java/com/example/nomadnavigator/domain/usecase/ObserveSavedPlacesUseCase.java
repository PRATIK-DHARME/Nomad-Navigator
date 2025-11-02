package com.example.nomadnavigator.domain.usecase;

import androidx.lifecycle.LiveData;

import com.example.nomadnavigator.domain.model.Place;
import com.example.nomadnavigator.domain.repository.PlaceRepository;

import java.util.List;

import javax.inject.Inject;

public class ObserveSavedPlacesUseCase {

    private final PlaceRepository repository;

    @Inject
    public ObserveSavedPlacesUseCase(PlaceRepository repository) {
        this.repository = repository;
    }

    public LiveData<List<Place>> execute() {
        return repository.observeSavedPlaces();
    }
}
