package edu.gatech.seclass.jobcompare6300;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface ComparisonSettingsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ComparisonSettings comparisonSettings);
    @Update
    void update(ComparisonSettings comparisonSettings);

    @Query("SELECT * FROM comparison_settings WHERE id = 1")
    ComparisonSettings getComparisonSettings();
}
