package com.moroccanholidays.app.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.moroccanholidays.app.data.model.Holiday;
import com.moroccanholidays.app.data.repository.HolidayRepository;

import java.util.List;

public class MainViewModel extends AndroidViewModel {
    private final HolidayRepository repository;
    private final LiveData<List<Holiday>> allHolidays;
    private final LiveData<List<Holiday>> favoriteHolidays;

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = new HolidayRepository(application);
        allHolidays = repository.getAllHolidays();
        favoriteHolidays = repository.getFavoriteHolidays();
    }

    public LiveData<List<Holiday>> getAllHolidays() {
        return allHolidays;
    }

    public LiveData<List<Holiday>> getFavoriteHolidays() {
        return favoriteHolidays;
    }

    public void updateHoliday(Holiday holiday) {
        repository.update(holiday);
    }
}
