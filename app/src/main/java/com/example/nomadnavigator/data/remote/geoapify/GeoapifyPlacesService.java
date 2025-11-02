package com.example.nomadnavigator.data.remote.geoapify;

import com.example.nomadnavigator.data.remote.geoapify.dto.GeoapifyPlaceDetailsResponse;
import com.example.nomadnavigator.data.remote.geoapify.dto.GeoapifyPlacesResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface GeoapifyPlacesService {

    @GET("v2/places")
    Call<GeoapifyPlacesResponse> getPlaces(
        @Query("categories") String categories,
        @Query("filter") String filter,
        @Query("bias") String bias,
        @Query("limit") int limit,
        @Query("lang") String language,
        @Query("apiKey") String apiKey
    );

    @GET("v2/place-details")
    Call<GeoapifyPlaceDetailsResponse> getPlaceDetails(
        @Query("id") String placeId,
        @Query("lang") String language,
        @Query("apiKey") String apiKey
    );
}
