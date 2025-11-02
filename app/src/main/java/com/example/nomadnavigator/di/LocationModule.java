package com.example.nomadnavigator.di;

import android.app.Application;

import com.example.nomadnavigator.location.DefaultLocationTracker;
import com.example.nomadnavigator.location.LocationTracker;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class LocationModule {

    @Provides
    @Singleton
    LocationTracker provideLocationTracker(Application application) {
        return new DefaultLocationTracker(application);
    }
}
