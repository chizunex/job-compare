package edu.gatech.seclass.jobcompare6300;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "comparison_settings")
public class ComparisonSettings {
    @PrimaryKey
    private int id = 1;
    private int yearlySalaryWeight;
    private int yearlyBonusWeight;
    private int match401kWeight;
    private int internetStipendWeight;
    private int accidentInsuranceWeight;
    private int tuitionReimbursementWeight;

    public ComparisonSettings() {
        yearlySalaryWeight = 1;
        yearlyBonusWeight = 1;
        match401kWeight = 1;
        internetStipendWeight = 1;
        accidentInsuranceWeight = 1;
        tuitionReimbursementWeight = 1;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getYearlySalaryWeight() { return yearlySalaryWeight; }
    public void setYearlySalaryWeight(int weight) { this.yearlySalaryWeight = weight; }

    public int getYearlyBonusWeight() { return yearlyBonusWeight; }
    public void setYearlyBonusWeight(int weight) { this.yearlyBonusWeight = weight; }

    public int getMatch401kWeight() { return match401kWeight; }
    public void setMatch401kWeight(int weight) { this.match401kWeight = weight; }

    public int getInternetStipendWeight() { return internetStipendWeight; }
    public void setInternetStipendWeight(int weight) { this.internetStipendWeight = weight; }

    public int getAccidentInsuranceWeight() { return accidentInsuranceWeight; }
    public void setAccidentInsuranceWeight(int weight) { this.accidentInsuranceWeight = weight; }

    public int getTuitionReimbursementWeight() { return tuitionReimbursementWeight; }
    public void setTuitionReimbursementWeight(int weight) { this.tuitionReimbursementWeight = weight; }

    public void resetWeights() {
        setYearlySalaryWeight(1);
        setYearlyBonusWeight(1);
        setMatch401kWeight(1);
        setInternetStipendWeight(1);
        setAccidentInsuranceWeight(1);
        setTuitionReimbursementWeight(1);
    }

    public int getTotalWeights() {
        return getYearlySalaryWeight() + getYearlyBonusWeight() + getMatch401kWeight() + getInternetStipendWeight() + getAccidentInsuranceWeight() + getTuitionReimbursementWeight();
    }
}
