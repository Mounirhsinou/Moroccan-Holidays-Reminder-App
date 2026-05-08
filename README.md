# Moroccan Holidays Reminder App

A fully offline, elegantly designed Android application for tracking Moroccan national and Islamic holidays. It offers a soft, premium Islamic-inspired UI with smooth animations, dark mode support, and offline Hijri calendar calculations.

## Features

- **100% Offline (with Optional API support)**: No internet, no accounts needed. Dynamic Islamic dates are calculated locally utilizing the powerful `android.icu.util.IslamicCalendar`.
- **Moroccan & Islamic Holidays**: Includes fixed national events and dynamic Islamic events (Ramadan, Eid, Ashura) which update dynamically every year without internet!
- **Countdown**: View exact days left for each event.
- **Local Notifications**: Automatic alerts (7 days before, 3 days before, and same day) using `AlarmManager`.
- **Soft Premium Aesthetic**: Warm, relaxing interface using soft green and gold. Clean rounded cards, comfortable spacing, and beautiful Arabic typography.
- **Favorites**: Mark any holiday as a favorite for quick access.
- **Search**: Instantly find specific holidays.
- **Modern UI**: Dark Mode, Material Design 3 components, RTL Arabic layout.
- **Animations**: Ready for integration with Lottie Animations for premium interactions.

## Tech Stack

- **Language**: Java
- **UI**: XML Layouts, Material Design 3, RecyclerView, CoordinatorLayout
- **Architecture**: MVVM
- **Database**: Room (SQLite)
- **Background Tasks**: AlarmManager, BroadcastReceiver
- **Islamic Engine**: Offline native `android.icu.util.IslamicCalendar`

## Setup Guide

1. Clone or download this repository.
2. Open Android Studio.
3. Click on **File > Open** and select the `MoroccanHolidays` directory.
4. Let Gradle sync and build the project.
5. Run the app on an emulator or physical device (Android 7.0 / API 24 or higher).

## Islamic Date Calculation Logic

To maintain a true offline-first approach without compromising accuracy:
1. National holidays use standard `java.util.Calendar`.
2. Islamic holidays are initialized with their fixed `Hijri` month and day.
3. The `HolidayRepository` dynamically calculates the Gregorian equivalent for the current (or next) year using `android.icu.util.IslamicCalendar`.
4. Dates are persisted securely in the Room database so that UI rendering remains blazing fast.

Enjoy your premium Moroccan Holidays app!

# Moroccan-Holidays-Reminder-App
