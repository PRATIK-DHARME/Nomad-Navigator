package com.example.nomadnavigator.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.nomadnavigator.data.local.dao.SavedPlaceDao;
import com.example.nomadnavigator.data.local.entity.SavedPlaceEntity;

@Database(entities = {SavedPlaceEntity.class}, version = 3, exportSchema = false)
public abstract class NomadDatabase extends RoomDatabase {
    public abstract SavedPlaceDao savedPlaceDao();
}
