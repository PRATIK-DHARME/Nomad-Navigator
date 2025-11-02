package com.example.nomadnavigator.di;

import com.example.nomadnavigator.BuildConfig;
import com.example.nomadnavigator.data.local.dao.SavedPlaceDao;
import com.example.nomadnavigator.data.remote.geoapify.GeoapifyPlacesService;
import com.example.nomadnavigator.data.remote.overpass.OverpassApiService;
import com.example.nomadnavigator.data.remote.wikidata.WikidataService;
import com.example.nomadnavigator.data.remote.wikipedia.WikipediaMediaService;
import com.example.nomadnavigator.data.remote.wikipedia.WikipediaService;
import com.example.nomadnavigator.data.repository.PlaceRepositoryImpl;
import com.example.nomadnavigator.domain.repository.PlaceRepository;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class RepositoryModule {

    @Provides
    @Singleton
    PlaceRepository providePlaceRepository(
        GeoapifyPlacesService geoapifyPlacesService,
        OverpassApiService overpassApiService,
        WikidataService wikidataService,
        WikipediaService wikipediaService,
        WikipediaMediaService wikipediaMediaService,
        SavedPlaceDao savedPlaceDao
    ) {
        return new PlaceRepositoryImpl(
            geoapifyPlacesService,
            overpassApiService,
            wikidataService,
            wikipediaService,
            wikipediaMediaService,
            savedPlaceDao,
            BuildConfig.GEOAPIFY_API_KEY
        );
    }
}
