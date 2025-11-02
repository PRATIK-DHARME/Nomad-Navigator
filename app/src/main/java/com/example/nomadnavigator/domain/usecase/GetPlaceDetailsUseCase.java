package com.example.nomadnavigator.domain.usecase;

import com.example.nomadnavigator.domain.model.PlaceDetails;
import com.example.nomadnavigator.domain.repository.PlaceRepository;
import com.example.nomadnavigator.domain.util.Result;

import javax.inject.Inject;

public class GetPlaceDetailsUseCase {

    private final PlaceRepository repository;

    @Inject
    public GetPlaceDetailsUseCase(PlaceRepository repository) {
        this.repository = repository;
    }

    public Result<PlaceDetails> execute(String xid) {
        return repository.fetchPlaceDetails(xid);
    }
}
