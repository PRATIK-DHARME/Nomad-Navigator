package com.example.nomadnavigator.domain.repository;

import androidx.lifecycle.LiveData;

import com.example.nomadnavigator.domain.model.CategoryType;
import com.example.nomadnavigator.domain.model.Coordinates;
import com.example.nomadnavigator.domain.model.Facility;
import com.example.nomadnavigator.domain.model.Place;
import com.example.nomadnavigator.domain.model.PlaceDetails;
import com.example.nomadnavigator.domain.util.Result;

import java.util.List;

public interface PlaceRepository {
    Result<List<Place>> fetchNearbyPlaces(Coordinates coordinates, CategoryType category, int radiusMeters);

    Result<PlaceDetails> fetchPlaceDetails(String xid);

    LiveData<List<Place>> observeSavedPlaces();

    Result<Boolean> toggleSaved(PlaceDetails place);

    boolean isSaved(String xid) throws Exception;

    Result<List<Facility>> fetchNearbyToilets(Coordinates coordinates, int radiusMeters);
}
