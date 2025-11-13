package edu.gatech.seclass.jobcompare6300;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {JobOffer.class, ComparisonSettings.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    public abstract JobOfferDao jobOfferDao();
    public abstract ComparisonSettingsDao comparisonSettingsDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "job_offer_database")
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
