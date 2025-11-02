package com.example.nomadnavigator.di;

import com.example.nomadnavigator.BuildConfig;
import com.example.nomadnavigator.data.remote.geoapify.GeoapifyPlacesService;
import com.example.nomadnavigator.data.remote.overpass.OverpassApiService;
import com.example.nomadnavigator.data.remote.wikidata.WikidataService;
import com.example.nomadnavigator.data.remote.wikipedia.WikipediaMediaService;
import com.example.nomadnavigator.data.remote.wikipedia.WikipediaService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import javax.inject.Named;
import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

@Module
@InstallIn(SingletonComponent.class)
public class NetworkModule {

    private static final String GEOAPIFY_BASE_URL = "https://api.geoapify.com/";
    private static final String OVERPASS_BASE_URL = "https://overpass-api.de/";
    private static final String WIKIDATA_BASE_URL = "https://www.wikidata.org/";
    private static final String WIKIPEDIA_BASE_URL = "https://en.wikipedia.org/api/rest_v1/";

    @Provides
    @Singleton
    HttpLoggingInterceptor provideLoggingInterceptor() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(BuildConfig.DEBUG ? HttpLoggingInterceptor.Level.BODY : HttpLoggingInterceptor.Level.BASIC);
        return interceptor;
    }

    @Provides
    @Singleton
    OkHttpClient provideOkHttpClient(HttpLoggingInterceptor loggingInterceptor) {
        return new OkHttpClient.Builder()
            .addInterceptor(chain -> chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", "NomadNavigator/1.0")
                    .build()
            ))
            .addInterceptor(loggingInterceptor)
            .build();
    }

    @Provides
    @Singleton
    Gson provideGson() {
        return new GsonBuilder()
            .setLenient()
            .create();
    }

    @Provides
    @Singleton
    @Named("Geoapify")
    Retrofit provideGeoapifyRetrofit(OkHttpClient client, Gson gson) {
        return new Retrofit.Builder()
            .baseUrl(GEOAPIFY_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build();
    }

    @Provides
    @Singleton
    @Named("Overpass")
    Retrofit provideOverpassRetrofit(OkHttpClient client, Gson gson) {
        return new Retrofit.Builder()
            .baseUrl(OVERPASS_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build();
    }

    @Provides
    @Singleton
    @Named("Wikidata")
    Retrofit provideWikidataRetrofit(OkHttpClient client, Gson gson) {
        return new Retrofit.Builder()
            .baseUrl(WIKIDATA_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build();
    }

    @Provides
    @Singleton
    @Named("Wikipedia")
    Retrofit provideWikipediaRetrofit(OkHttpClient client, Gson gson) {
        return new Retrofit.Builder()
            .baseUrl(WIKIPEDIA_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build();
    }

    @Provides
    @Singleton
    GeoapifyPlacesService provideGeoapifyService(@Named("Geoapify") Retrofit retrofit) {
        return retrofit.create(GeoapifyPlacesService.class);
    }

    @Provides
    @Singleton
    OverpassApiService provideOverpassService(@Named("Overpass") Retrofit retrofit) {
        return retrofit.create(OverpassApiService.class);
    }

    @Provides
    @Singleton
    WikidataService provideWikidataService(@Named("Wikidata") Retrofit retrofit) {
        return retrofit.create(WikidataService.class);
    }

    @Provides
    @Singleton
    WikipediaService provideWikipediaService(@Named("Wikipedia") Retrofit retrofit) {
        return retrofit.create(WikipediaService.class);
    }

    @Provides
    @Singleton
    WikipediaMediaService provideWikipediaMediaService(@Named("Wikipedia") Retrofit retrofit) {
        return retrofit.create(WikipediaMediaService.class);
    }
}
