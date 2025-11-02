package com.example.nomadnavigator.domain.usecase;

import com.example.nomadnavigator.domain.model.PlaceDetails;
import com.example.nomadnavigator.domain.repository.PlaceRepository;
import com.example.nomadnavigator.domain.util.Result;

import javax.inject.Inject;

public class ToggleSavedPlaceUseCase {

    private final PlaceRepository repository;

    @Inject
    public ToggleSavedPlaceUseCase(PlaceRepository repository) {
        this.repository = repository;
    }

    public Result<Boolean> execute(PlaceDetails placeDetails) {
        return repository.toggleSaved(placeDetails);
    }
}
