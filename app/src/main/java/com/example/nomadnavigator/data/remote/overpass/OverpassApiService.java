package com.example.nomadnavigator.data.remote.overpass;

import com.example.nomadnavigator.data.remote.overpass.dto.OverpassResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface OverpassApiService {

    @GET("api/interpreter")
    Call<OverpassResponse> query(@Query("data") String query);
}
