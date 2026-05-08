package com.moroccanholidays.app.data.repository;

import android.app.Application;
import android.icu.util.IslamicCalendar;
import android.icu.util.TimeZone;
import android.icu.util.ULocale;

import androidx.lifecycle.LiveData;

import com.moroccanholidays.app.data.local.AppDatabase;
import com.moroccanholidays.app.data.local.HolidayDao;
import com.moroccanholidays.app.data.model.Holiday;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HolidayRepository {
    private final HolidayDao holidayDao;
    private final LiveData<List<Holiday>> allHolidays;
    private final LiveData<List<Holiday>> favoriteHolidays;
    private final ExecutorService executorService;

    public HolidayRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        holidayDao = db.holidayDao();
        allHolidays = holidayDao.getAllHolidays();
        favoriteHolidays = holidayDao.getFavoriteHolidays();
        executorService = Executors.newSingleThreadExecutor();
        
        checkAndInitData();
    }

    private void checkAndInitData() {
        executorService.execute(() -> {
            if (holidayDao.getCount() == 0) {
                initHolidays();
            } else {
                updateDynamicHolidays();
            }
        });
    }

    private void initHolidays() {
        List<Holiday> initialHolidays = new ArrayList<>();
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int currentYear = cal.get(java.util.Calendar.YEAR);
        
        // Fixed Moroccan National Holidays
        initialHolidays.add(new Holiday("تقديم وثيقة الاستقلال", getMillis(currentYear, java.util.Calendar.JANUARY, 11), false));
        initialHolidays.add(new Holiday("رأس السنة الأمازيغية", getMillis(currentYear, java.util.Calendar.JANUARY, 14), false));
        initialHolidays.add(new Holiday("عيد الشغل", getMillis(currentYear, java.util.Calendar.MAY, 1), false));
        initialHolidays.add(new Holiday("عيد العرش", getMillis(currentYear, java.util.Calendar.JULY, 30), false));
        initialHolidays.add(new Holiday("يوم وادي الذهب", getMillis(currentYear, java.util.Calendar.AUGUST, 14), false));
        initialHolidays.add(new Holiday("ذكرى ثورة الملك والشعب", getMillis(currentYear, java.util.Calendar.AUGUST, 20), false));
        initialHolidays.add(new Holiday("عيد الشباب", getMillis(currentYear, java.util.Calendar.AUGUST, 21), false));
        initialHolidays.add(new Holiday("ذكرى المسيرة الخضراء", getMillis(currentYear, java.util.Calendar.NOVEMBER, 6), false));
        initialHolidays.add(new Holiday("عيد الاستقلال", getMillis(currentYear, java.util.Calendar.NOVEMBER, 18), false));
        
        // Dynamic Islamic Holidays (Month is 0-indexed in IslamicCalendar)
        // 1 Muharram - Islamic New Year
        initialHolidays.add(new Holiday("رأس السنة الهجرية", 0, 1));
        // 10 Muharram - Ashura
        initialHolidays.add(new Holiday("يوم عاشوراء", 0, 10));
        // 12 Rabi' al-Awwal - Mawlid Nabawi
        initialHolidays.add(new Holiday("عيد المولد النبوي", 2, 12));
        // 1 Ramadan
        initialHolidays.add(new Holiday("بداية شهر رمضان", 8, 1));
        // 1 Shawwal - Eid al-Fitr
        initialHolidays.add(new Holiday("عيد الفطر", 9, 1));
        // 10 Dhu al-Hijjah - Eid al-Adha
        initialHolidays.add(new Holiday("عيد الأضحى", 11, 10));

        // Calculate current Gregorian dates for Islamic holidays
        for (Holiday h : initialHolidays) {
            if (h.isIslamic()) {
                h.setDateMillis(calculateHijriToGregorian(h.getHijriMonth(), h.getHijriDay()));
            }
        }
        
        holidayDao.insertAll(initialHolidays);
    }
    
    private void updateDynamicHolidays() {
        List<Holiday> holidays = holidayDao.getAllHolidaysSync();
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int currentYear = cal.get(java.util.Calendar.YEAR);
        
        for (Holiday h : holidays) {
            if (h.isIslamic()) {
                long newDate = calculateHijriToGregorian(h.getHijriMonth(), h.getHijriDay());
                if (h.getDateMillis() != newDate) {
                    h.setDateMillis(newDate);
                    holidayDao.update(h);
                }
            } else {
                java.util.Calendar hCal = java.util.Calendar.getInstance();
                hCal.setTimeInMillis(h.getDateMillis());
                int hMonth = hCal.get(java.util.Calendar.MONTH);
                int hDay = hCal.get(java.util.Calendar.DAY_OF_MONTH);
                long newDate = getMillis(currentYear, hMonth, hDay);
                // If the holiday passed more than a day ago, set for next year
                if (newDate < System.currentTimeMillis() - 24 * 60 * 60 * 1000) {
                    newDate = getMillis(currentYear + 1, hMonth, hDay);
                }
                if (h.getDateMillis() != newDate) {
                    h.setDateMillis(newDate);
                    holidayDao.update(h);
                }
            }
        }
    }

    private long getMillis(int year, int month, int day) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(year, month, day, 0, 0, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private long calculateHijriToGregorian(int hijriMonth, int hijriDay) {
        // Calculate Hijri to Gregorian conversion natively using ICU
        IslamicCalendar ic = new IslamicCalendar(TimeZone.getDefault(), ULocale.getDefault());
        java.util.Calendar now = java.util.Calendar.getInstance();
        
        ic.setTimeInMillis(now.getTimeInMillis());
        int currentHijriYear = ic.get(IslamicCalendar.YEAR);
        
        ic.set(IslamicCalendar.YEAR, currentHijriYear);
        ic.set(IslamicCalendar.MONTH, hijriMonth);
        ic.set(IslamicCalendar.DATE, hijriDay);
        ic.set(IslamicCalendar.HOUR_OF_DAY, 0);
        ic.set(IslamicCalendar.MINUTE, 0);
        ic.set(IslamicCalendar.SECOND, 0);
        ic.set(IslamicCalendar.MILLISECOND, 0);
        
        long dateMillis = ic.getTimeInMillis();
        
        // If the date has passed, calculate for next Hijri year
        if (dateMillis < now.getTimeInMillis() - 24 * 60 * 60 * 1000) {
            ic.set(IslamicCalendar.YEAR, currentHijriYear + 1);
            dateMillis = ic.getTimeInMillis();
        }
        
        return dateMillis;
    }

    public LiveData<List<Holiday>> getAllHolidays() {
        return allHolidays;
    }

    public LiveData<List<Holiday>> getFavoriteHolidays() {
        return favoriteHolidays;
    }

    public void update(Holiday holiday) {
        executorService.execute(() -> holidayDao.update(holiday));
    }
}
