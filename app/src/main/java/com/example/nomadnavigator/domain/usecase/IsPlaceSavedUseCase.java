package com.example.nomadnavigator.domain.usecase;

import com.example.nomadnavigator.domain.repository.PlaceRepository;

import javax.inject.Inject;

public class IsPlaceSavedUseCase {

    private final PlaceRepository repository;

    @Inject
    public IsPlaceSavedUseCase(PlaceRepository repository) {
        this.repository = repository;
    }

    public boolean execute(String xid) throws Exception {
        return repository.isSaved(xid);
    }
}
