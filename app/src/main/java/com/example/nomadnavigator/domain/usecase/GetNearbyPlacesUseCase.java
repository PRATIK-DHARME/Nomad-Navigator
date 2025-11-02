package com.example.nomadnavigator.domain.usecase;

import com.example.nomadnavigator.domain.model.CategoryType;
import com.example.nomadnavigator.domain.model.Coordinates;
import com.example.nomadnavigator.domain.model.Place;
import com.example.nomadnavigator.domain.repository.PlaceRepository;
import com.example.nomadnavigator.domain.util.Result;

import java.util.List;

import javax.inject.Inject;

public class GetNearbyPlacesUseCase {

    private final PlaceRepository repository;

    @Inject
    public GetNearbyPlacesUseCase(PlaceRepository repository) {
        this.repository = repository;
    }

    public Result<List<Place>> execute(Coordinates coordinates, CategoryType category, int radiusMeters) {
        return repository.fetchNearbyPlaces(coordinates, category, radiusMeters);
    }
}
