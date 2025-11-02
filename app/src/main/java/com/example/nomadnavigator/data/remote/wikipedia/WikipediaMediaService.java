package com.example.nomadnavigator.data.remote.wikipedia;

import com.example.nomadnavigator.data.remote.wikipedia.dto.WikipediaMediaResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface WikipediaMediaService {

    @GET("page/media-list/{title}")
    Call<WikipediaMediaResponse> getMediaList(@Path("title") String encodedTitle);
}
