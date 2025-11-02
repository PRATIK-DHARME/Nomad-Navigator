package com.example.nomadnavigator.di;

import android.app.Application;

import androidx.room.Room;

import com.example.nomadnavigator.data.local.NomadDatabase;
import com.example.nomadnavigator.data.local.dao.SavedPlaceDao;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class DatabaseModule {

    @Provides
    @Singleton
    NomadDatabase provideDatabase(Application application) {
        return Room.databaseBuilder(application, NomadDatabase.class, "nomad-navigator.db")
            .fallbackToDestructiveMigration()
            .build();
    }

    @Provides
    SavedPlaceDao provideSavedPlaceDao(NomadDatabase database) {
        return database.savedPlaceDao();
    }
}
