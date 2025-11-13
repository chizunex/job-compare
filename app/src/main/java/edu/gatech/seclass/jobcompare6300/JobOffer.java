package edu.gatech.seclass.jobcompare6300;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "job_offers")
public class JobOffer {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String title;
    private String company;
    private String city;
    private String state;
    private int costOfLiving;
    private double yearlySalary;
    private double yearlyBonus;
    private int match401k;
    private double internetStipend;
    private double accidentInsurance;
    private double tuitionReimbursement;
    private boolean isCurrentJob;
    private double jobScore;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public int getCostOfLiving() {
        return costOfLiving;
    }

    public void setCostOfLiving(int costOfLiving) {
        this.costOfLiving = costOfLiving;
    }

    public double getYearlySalary() {
        return yearlySalary;
    }

    public void setYearlySalary(double yearlySalary) {
        this.yearlySalary = yearlySalary;
    }

    public double getYearlyBonus() {
        return yearlyBonus;
    }

    public void setYearlyBonus(double yearlyBonus) {
        this.yearlyBonus = yearlyBonus;
    }

    public int getMatch401k() {
        return match401k;
    }

    public void setMatch401k(int match401k) {
        this.match401k = match401k;
    }

    public double getInternetStipend() {
        return internetStipend;
    }

    public void setInternetStipend(double internetStipend) {
        this.internetStipend = internetStipend;
    }

    public double getAccidentInsurance() {
        return accidentInsurance;
    }

    public void setAccidentInsurance(double accidentInsurance) {
        this.accidentInsurance = accidentInsurance;
    }

    public double getTuitionReimbursement() {
        return tuitionReimbursement;
    }

    public void setTuitionReimbursement(double tuitionReimbursement) {
        this.tuitionReimbursement = tuitionReimbursement;
    }

    public boolean getIsCurrentJob() {return isCurrentJob;}

    public void setIsCurrentJob(boolean isCurrentJob) {this.isCurrentJob = isCurrentJob;}

    public double getJobScore() {return jobScore;}

    public void setJobScore(double jobScore) {
        this.jobScore = jobScore;
    }
}