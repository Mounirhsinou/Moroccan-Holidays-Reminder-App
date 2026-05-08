package com.moroccanholidays.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.moroccanholidays.app.data.model.Holiday;

import java.util.List;

@Dao
public interface HolidayDao {
    @Query("SELECT * FROM holidays ORDER BY dateMillis ASC")
    LiveData<List<Holiday>> getAllHolidays();

    @Query("SELECT * FROM holidays ORDER BY dateMillis ASC")
    List<Holiday> getAllHolidaysSync();

    @Query("SELECT * FROM holidays WHERE isFavorite = 1 ORDER BY dateMillis ASC")
    LiveData<List<Holiday>> getFavoriteHolidays();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Holiday> holidays);

    @Update
    void update(Holiday holiday);

    @Query("SELECT COUNT(*) FROM holidays")
    int getCount();
}
