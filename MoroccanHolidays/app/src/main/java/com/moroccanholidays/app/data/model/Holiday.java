package com.moroccanholidays.app.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "holidays")
public class Holiday {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private long dateMillis;
    private boolean isIslamic;
    private boolean isFavorite;
    private int hijriMonth; // 0 if not islamic, 1-12 for islamic months
    private int hijriDay;

    // Standard constructor for Gregorian
    public Holiday(String name, long dateMillis, boolean isIslamic) {
        this.name = name;
        this.dateMillis = dateMillis;
        this.isIslamic = isIslamic;
        this.isFavorite = false;
        this.hijriMonth = 0;
        this.hijriDay = 0;
    }

    // Constructor for Islamic
    @Ignore
    public Holiday(String name, int hijriMonth, int hijriDay) {
        this.name = name;
        this.isIslamic = true;
        this.isFavorite = false;
        this.hijriMonth = hijriMonth;
        this.hijriDay = hijriDay;
        this.dateMillis = 0; // To be calculated
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public long getDateMillis() { return dateMillis; }
    public void setDateMillis(long dateMillis) { this.dateMillis = dateMillis; }
    
    public boolean isIslamic() { return isIslamic; }
    public void setIslamic(boolean islamic) { isIslamic = islamic; }
    
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
    
    public int getHijriMonth() { return hijriMonth; }
    public void setHijriMonth(int hijriMonth) { this.hijriMonth = hijriMonth; }
    
    public int getHijriDay() { return hijriDay; }
    public void setHijriDay(int hijriDay) { this.hijriDay = hijriDay; }
}
