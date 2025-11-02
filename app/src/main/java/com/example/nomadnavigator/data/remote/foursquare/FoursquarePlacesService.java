package com.example.nomadnavigator.data.remote.foursquare;

import com.example.nomadnavigator.data.remote.foursquare.dto.FoursquarePlaceDetailsResponse;
import com.example.nomadnavigator.data.remote.foursquare.dto.FoursquarePlacesSearchResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface FoursquarePlacesService {

    @GET("places/search")
    Call<FoursquarePlacesSearchResponse> searchPlaces(
        @Query("ll") String latLon,
        @Query("radius") int radiusMeters,
        @Query("limit") int limit,
        @Query("query") String query,
        @Query("sort") String sort
    );

    @GET("places/{id}")
    Call<FoursquarePlaceDetailsResponse> getPlaceDetails(
        @Path("id") String fsqId,
        @Query("fields") String fields
    );
}
