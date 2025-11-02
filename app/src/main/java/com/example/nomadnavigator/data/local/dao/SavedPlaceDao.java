package com.example.nomadnavigator.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.nomadnavigator.data.local.entity.SavedPlaceEntity;

import java.util.List;

@Dao
public interface SavedPlaceDao {

    @Query("SELECT * FROM saved_places ORDER BY name ASC")
    LiveData<List<SavedPlaceEntity>> observeSavedPlaces();

    @Query("SELECT * FROM saved_places WHERE xid = :xid LIMIT 1")
    SavedPlaceEntity getSavedPlace(String xid);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(SavedPlaceEntity entity);

    @Delete
    void delete(SavedPlaceEntity entity);
}
