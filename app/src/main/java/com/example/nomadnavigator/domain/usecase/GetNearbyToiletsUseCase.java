package com.example.nomadnavigator.domain.usecase;

import com.example.nomadnavigator.domain.model.Coordinates;
import com.example.nomadnavigator.domain.model.Facility;
import com.example.nomadnavigator.domain.repository.PlaceRepository;
import com.example.nomadnavigator.domain.util.Result;

import java.util.List;

import javax.inject.Inject;

public class GetNearbyToiletsUseCase {

    private final PlaceRepository repository;

    @Inject
    public GetNearbyToiletsUseCase(PlaceRepository repository) {
        this.repository = repository;
    }

    public Result<List<Facility>> execute(Coordinates coordinates, int radiusMeters) {
        return repository.fetchNearbyToilets(coordinates, radiusMeters);
    }
}
