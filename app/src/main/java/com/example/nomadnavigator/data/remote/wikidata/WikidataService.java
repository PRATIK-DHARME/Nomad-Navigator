package com.example.nomadnavigator.data.remote.wikidata;

import com.example.nomadnavigator.data.remote.wikidata.dto.WikidataEntityResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface WikidataService {

    @GET("wiki/Special:EntityData/{id}.json")
    Call<WikidataEntityResponse> getEntity(@Path("id") String id);
}
