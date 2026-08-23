/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.mainmedicare;

/**
 *
 * @author Phumzile
 */
import java.util.Arrays;

/**
 * Core logic for the MediCare Hospital Patient Admission System.
 * Holds all data in plain arrays (as required) and is kept separate
 * from console I/O so it can be unit tested directly.
 */
public class HospitalSystem {

    public static final int MAX_PATIENTS = 100;
    public static final int TOTAL_BEDS = 20;      // 4 x 5 layout: B01..B20
    public static final int BEDS_PER_ROW = 5;
    public static final int WARD_NUMBER = 1;      // single ward for this assignment

    private Patient[] patients = new Patient[MAX_PATIENTS];
    private int patientCount = 0;

    // bedOccupant[i] == 0  -> bed (i+1) i.e. B(i+1) is free
    // bedOccupant[i] == id -> bed (i+1) is occupied by patient with that ID
    private int[] bedOccupant = new int[TOTAL_BEDS];

    // Feature 1: Patient Management
    /** Registers a new patient. Returns false if the ID is already in use or the list is full. */
    public boolean registerPatient(Patient patient) {
        if (findPatientIndex(patient.getPatientId()) != -1) {
            return false; // duplicate patient ID
        }
        if (patientCount >= MAX_PATIENTS) {
            return false; // no room left
        }
        patients[patientCount] = patient;
        patientCount++;
        return true;
    }

    /** Searches for a patient by ID. Returns null if not found. */
    public Patient searchPatientById(int id) {
        int idx = findPatientIndex(id);
        return (idx == -1) ? null : patients[idx];
    }

    /** Updates the editable details of an existing patient. Returns false if not found. */
    public boolean updatePatient(int id, String firstName, String lastName, int age,
                                  String gender, String medicalCondition) {
        Patient p = searchPatientById(id);
        if (p == null) {
            return false;
        }
        p.setFirstName(firstName);
        p.setLastName(lastName);
        p.setAge(age);
        p.setGender(gender);
        p.setMedicalCondition(medicalCondition);
        return true;
    }

    /** Deletes a patient, releasing any bed they occupy. Returns false if not found. */
    public boolean deletePatient(int id) {
        int idx = findPatientIndex(id);
        if (idx == -1) {
            return false;
        }

        releaseBed(id); // free up the bed first, if any

        for (int i = idx; i < patientCount - 1; i++) {
            patients[i] = patients[i + 1];
        }
        patients[patientCount - 1] = null;
        patientCount--;
        return true;
    }

    /** Returns a trimmed copy of all currently registered patients. */
    public Patient[] getAllPatients() {
        return Arrays.copyOf(patients, patientCount);
    }

    public int getPatientCount() {
        return patientCount;
    }

    private int findPatientIndex(int id) {
        for (int i = 0; i < patientCount; i++) {
            if (patients[i].getPatientId() == id) {
                return i;
            }
        }
        return -1;
    }
    // Feature 2: Bed Management
    /**
     * Allocates the next available bed to the given inpatient.
     * Return codes:
     *   >0  -> success, the bed number allocated
     *   -1  -> no such patient
     *   -2  -> patient is not an inpatient
     *   -3  -> patient already has a bed
     *   -4  -> no beds available
     */
    public int allocateBed(int patientId) {
        Patient p = searchPatientById(patientId);
        if (p == null) {
            return -1;
        }
        if (!(p instanceof Inpatient)) {
            return -2;
        }
        Inpatient inpatient = (Inpatient) p;
        if (inpatient.getBedNumber() != 0) {
            return -3;
        }

        for (int i = 0; i < TOTAL_BEDS; i++) {
            if (bedOccupant[i] == 0) {
                bedOccupant[i] = patientId;
                inpatient.setBedNumber(i + 1);
                return i + 1;
            }
        }
        return -4; // ward is full
    }

    /** Releases the bed occupied by the given patient. Returns false if there was nothing to release. */
    public boolean releaseBed(int patientId) {
        Patient p = searchPatientById(patientId);
        if (!(p instanceof Inpatient)) {
            return false;
        }
        Inpatient inpatient = (Inpatient) p;
        int bedNo = inpatient.getBedNumber();
        if (bedNo == 0) {
            return false;
        }
        bedOccupant[bedNo - 1] = 0;
        inpatient.setBedNumber(0);
        return true;
    }

    public boolean isBedOccupied(int bedNumber) {
        return bedOccupant[bedNumber - 1] != 0;
    }

    /** Returns the array of bed occupants (0 = empty, else the patient ID in that bed). */
    public int[] getBedOccupantArray() {
        return Arrays.copyOf(bedOccupant, TOTAL_BEDS);
    }

    public int getOccupiedBedCount() {
        int count = 0;
        for (int occupant : bedOccupant) {
            if (occupant != 0) {
                count++;
            }
        }
        return count;
    }

    public int getAvailableBedCount() {
        return TOTAL_BEDS - getOccupiedBedCount();
    }

    // ======================================================
    // Feature 3: Reports
    // ======================================================

    public double getOccupancyPercentage() {
        return (getOccupiedBedCount() * 100.0) / TOTAL_BEDS;
    }
    // Sorting (bubble sort, arrays only)
    public void sortPatientsBySurname() {
        for (int i = 0; i < patientCount - 1; i++) {
            for (int j = 0; j < patientCount - 1 - i; j++) {
                if (patients[j].getLastName().compareToIgnoreCase(patients[j + 1].getLastName()) > 0) {
                    swap(j, j + 1);
                }
            }
        }
    }

    public void sortPatientsById() {
        for (int i = 0; i < patientCount - 1; i++) {
            for (int j = 0; j < patientCount - 1 - i; j++) {
                if (patients[j].getPatientId() > patients[j + 1].getPatientId()) {
                    swap(j, j + 1);
                }
            }
        }
    }

    private void swap(int a, int b) {
        Patient temp = patients[a];
        patients[a] = patients[b];
        patients[b] = temp;
    }
}
