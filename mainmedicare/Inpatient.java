/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mainmedicare;

/**
 *
 * @author Phumzile
 */
/**
 * Represents a patient admitted to the ward.
 * Extends Patient and adds ward/bed information.
 * A bedNumber of 0 means no bed has been allocated yet.
 */
public class Inpatient extends Patient {

    private int wardNumber;
    private int bedNumber;

    public Inpatient(int patientId, String firstName, String lastName, int age,
                      String gender, String medicalCondition, int wardNumber) {
        super(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
        this.bedNumber = 0; // not allocated yet
    }

    public int getWardNumber() {
        return wardNumber;
    }

    public int getBedNumber() {
        return bedNumber;
    }

    public void setBedNumber(int bedNumber) {
        this.bedNumber = bedNumber;
    }

    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Ward Number      : " + wardNumber);
        System.out.println("Bed Number       : " +
                (bedNumber == 0 ? "Not allocated" : String.format("B%02d", bedNumber)));
    }
}