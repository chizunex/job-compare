package edu.gatech.seclass.jobcompare6300;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface JobOfferDao {

    @Insert
    void insert(JobOffer jobOffer);

    @Update
    void update(JobOffer jobOffer);

    @Query("SELECT * FROM job_offers ORDER BY jobScore DESC")
    List<JobOffer> getAllJobOffers();

    @Query("SELECT * FROM job_offers WHERE id = :id")
    JobOffer getJobOfferById(int id);

    @Query("SELECT Count(*) FROM job_offers")
    int getJobOffersCount();

    @Query("SELECT * FROM job_offers WHERE isCurrentJob = 1 LIMIT 1")
    JobOffer getCurrentJob();

    @Query("SELECT * FROM job_offers ORDER BY id DESC LIMIT 1")
    JobOffer getLastInsertedJobOffer();
}
