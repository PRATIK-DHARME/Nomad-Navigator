package com.example.nomadnavigator.data.remote.wikipedia;

import com.example.nomadnavigator.data.remote.wikipedia.dto.WikipediaSummaryResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface WikipediaService {

    @GET("page/summary/{title}")
    Call<WikipediaSummaryResponse> getPageSummary(@Path("title") String encodedTitle);
}
