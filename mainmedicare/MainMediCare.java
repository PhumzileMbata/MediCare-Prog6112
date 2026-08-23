/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mainmedicare;

/**
 *
 * @author Phumzile
 */
import java.util.Scanner;

/**
 * MediCare Hospital - Patient Admission System
 * Console-based, menu-driven entry point. All business logic lives in
 * HospitalSystem; this class only handles user interaction and input validation.
 */
public class MainMediCare {

    static Scanner sc = new Scanner(System.in);
    static HospitalSystem hospital = new HospitalSystem();

    public static void main(String[] args) {
        System.out.println(" MEDICARE HOSPITAL - PATIENT ADMISSION SYSTEM");
       
        int choice;
        do {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Patient Management");
            System.out.println("2. Bed Management");
            System.out.println("3. Reports");
            System.out.println("4. Sort Patients");
            System.out.println("0. Exit");
            choice = readInt("Enter your choice: ", 0, 4);

            switch (choice) {
                case 1 -> patientMenu();
                case 2 -> bedMenu();
                case 3 -> reportsMenu();
                case 4 -> sortMenu();
                case 0 -> System.out.println("Goodbye!");
            }
        } while (choice != 0);

        sc.close();
    }
    // Feature 1: Patient Management menu
   
    static void patientMenu() {
        int choice;
        do {
            System.out.println("\n----- Patient Management -----");
            System.out.println("1. Register a new patient");
            System.out.println("2. Search for a patient using Patient ID");
            System.out.println("3. Update an existing patient's details");
            System.out.println("4. Delete a patient");
            System.out.println("5. Display all registered patients");
            System.out.println("0. Back to Main Menu");
            choice = readInt("Enter your choice: ", 0, 5);

            switch (choice) {
                case 1 -> registerPatient();
                case 2 -> searchPatient();
                case 3 -> updatePatient();
                case 4 -> deletePatient();
                case 5 -> displayAllPatients();
            }
        } while (choice != 0);
    }

    static void registerPatient() {
        int id = readInt("Enter Patient ID: ", 1, Integer.MAX_VALUE);
        if (hospital.searchPatientById(id) != null) {
            System.out.println("A patient with that ID already exists. Registration cancelled.");
            return;
        }

        String firstName = readNonEmptyString("Enter First Name: ");
        String lastName = readNonEmptyString("Enter Last Name: ");
        int age = readInt("Enter Age: ", 0, 130);
        String gender = readNonEmptyString("Enter Gender: ");
        String condition = readNonEmptyString("Enter Medical Condition: ");

        System.out.println("Select Patient Category:");
        System.out.println("1. Inpatient");
        System.out.println("2. Outpatient");
        System.out.println("3. Emergency");
        int catChoice = readInt("Enter choice: ", 1, 3);

        Patient patient;
        if (catChoice == 1) {
            patient = new Inpatient(id, firstName, lastName, age, gender, condition, HospitalSystem.WARD_NUMBER);
        } else {
            PatientCategory category = (catChoice == 2) ? PatientCategory.OUTPATIENT : PatientCategory.EMERGENCY;
            patient = new Patient(id, firstName, lastName, age, gender, condition, category);
        }

        boolean success = hospital.registerPatient(patient);
        if (success) {
            System.out.println("Patient registered successfully.");
            if (catChoice == 1) {
                System.out.println("Note: use 'Bed Management > Allocate a bed' to assign this inpatient a bed.");
            }
        } else {
            System.out.println("Registration failed (duplicate ID or patient list full).");
        }
    }

    static void searchPatient() {
        int id = readInt("Enter Patient ID to search: ", 1, Integer.MAX_VALUE);
        Patient p = hospital.searchPatientById(id);
        if (p == null) {
            System.out.println("No patient found with ID " + id + ".");
        } else {
            System.out.println();
            p.displayDetails();
        }
    }

    static void updatePatient() {
        int id = readInt("Enter Patient ID to update: ", 1, Integer.MAX_VALUE);
        Patient p = hospital.searchPatientById(id);
        if (p == null) {
            System.out.println("No patient found with ID " + id + ".");
            return;
        }

        System.out.println("Leave fields as prompted - enter new values below.");
        String firstName = readNonEmptyString("Enter First Name (" + p.getFirstName() + "): ");
        String lastName = readNonEmptyString("Enter Last Name (" + p.getLastName() + "): ");
        int age = readInt("Enter Age (" + p.getAge() + "): ", 0, 130);
        String gender = readNonEmptyString("Enter Gender (" + p.getGender() + "): ");
        String condition = readNonEmptyString("Enter Medical Condition (" + p.getMedicalCondition() + "): ");

        hospital.updatePatient(id, firstName, lastName, age, gender, condition);
        System.out.println("Patient details updated successfully.");
    }

    static void deletePatient() {
        int id = readInt("Enter Patient ID to delete: ", 1, Integer.MAX_VALUE);
        boolean success = hospital.deletePatient(id);
        System.out.println(success
                ? "Patient deleted successfully (bed released, if any)."
                : "No patient found with that ID.");
    }

    static void displayAllPatients() {
        Patient[] all = hospital.getAllPatients();
        if (all.length == 0) {
            System.out.println("No patients registered.");
            return;
        }
        System.out.println("\n--- All Registered Patients (" + all.length + ") ---");
        for (Patient p : all) {
            System.out.println("----------------------------------");
            p.displayDetails();
        }
    }

    // ======================================================
    // Feature 2: Bed Management menu
    // ======================================================
    static void bedMenu() {
        int choice;
        do {
            System.out.println("\n----- Bed Management -----");
            System.out.println("1. Allocate a bed to an inpatient");
            System.out.println("2. Release a bed");
            System.out.println("3. Display ward layout");
            System.out.println("4. Display available beds");
            System.out.println("5. Display occupied beds");
            System.out.println("0. Back to Main Menu");
            choice = readInt("Enter your choice: ", 0, 5);

            switch (choice) {
                case 1 -> allocateBed();
                case 2 -> releaseBed();
                case 3 -> displayWardLayout();
                case 4 -> displayAvailableBeds();
                case 5 -> displayOccupiedBeds();
            }
        } while (choice != 0);
    }

    static void allocateBed() {
        int id = readInt("Enter Patient ID: ", 1, Integer.MAX_VALUE);
        int result = hospital.allocateBed(id);

        if (result > 0) {
            System.out.println("Bed " + String.format("B%02d", result) + " allocated successfully.");
        } else if (result == -1) {
            System.out.println("No patient found with that ID.");
        } else if (result == -2) {
            System.out.println("Only inpatients may be allocated a bed.");
        } else if (result == -3) {
            System.out.println("This patient already has a bed allocated.");
        } else if (result == -4) {
            System.out.println("No beds available. The ward is full.");
        }
    }

    static void releaseBed() {
        int id = readInt("Enter Patient ID: ", 1, Integer.MAX_VALUE);
        boolean success = hospital.releaseBed(id);
        System.out.println(success ? "Bed released successfully." : "That patient does not currently occupy a bed.");
    }

    static void displayWardLayout() {
        int[] beds = hospital.getBedOccupantArray();
        System.out.println("\n--- Ward Layout (Ward " + HospitalSystem.WARD_NUMBER + ") ---");
        for (int i = 0; i < beds.length; i++) {
            String label = String.format("B%02d", i + 1);
            String status = (beds[i] == 0) ? "[Free]" : "[Occ]";
            System.out.print(label + status + "\t");
            if ((i + 1) % HospitalSystem.BEDS_PER_ROW == 0) {
                System.out.println();
            }
        }
    }

    static void displayAvailableBeds() {
        int[] beds = hospital.getBedOccupantArray();
        System.out.println("\n--- Available Beds ---");
        boolean any = false;
        for (int i = 0; i < beds.length; i++) {
            if (beds[i] == 0) {
                System.out.println(String.format("B%02d", i + 1));
                any = true;
            }
        }
        if (!any) {
            System.out.println("No beds available.");
        }
    }

    static void displayOccupiedBeds() {
        int[] beds = hospital.getBedOccupantArray();
        System.out.println("\n--- Occupied Beds ---");
        boolean any = false;
        for (int i = 0; i < beds.length; i++) {
            if (beds[i] != 0) {
                Patient p = hospital.searchPatientById(beds[i]);
                String name = (p != null) ? (p.getFirstName() + " " + p.getLastName()) : "Unknown";
                System.out.println(String.format("B%02d", i + 1) + " - " + name + " (ID " + beds[i] + ")");
                any = true;
            }
        }
        if (!any) {
            System.out.println("No beds currently occupied.");
        }
    }

    // ======================================================
    // Feature 3: Reports menu
    // ======================================================
    static void reportsMenu() {
        int choice;
        do {
            System.out.println("\n----- Reports -----");
            System.out.println("1. Display all registered patients");
            System.out.println("2. Display all available beds");
            System.out.println("3. Display all occupied beds");
            System.out.println("4. Total number of registered patients");
            System.out.println("5. Total number of occupied beds");
            System.out.println("6. Ward occupancy percentage");
            System.out.println("0. Back to Main Menu");
            choice = readInt("Enter your choice: ", 0, 6);

            switch (choice) {
                case 1: displayAllPatients(); break;
                case 2: displayAvailableBeds(); break;
                case 3: displayOccupiedBeds(); break;
                case 4: System.out.println("Total registered patients: " + hospital.getPatientCount()); break;
                case 5: System.out.println("Total occupied beds: " + hospital.getOccupiedBedCount()); break;
                case 6: System.out.printf("Ward occupancy: %.1f%%%n", hospital.getOccupancyPercentage()); break;
            }
        } while (choice != 0);
    }

    // ======================================================
    // Sort menu
    // ======================================================
    static void sortMenu() {
        int choice;
        do {
            System.out.println("\n----- Sort Patients -----");
            System.out.println("1. Sort by surname");
            System.out.println("2. Sort by Patient ID");
            System.out.println("0. Back to Main Menu");
            choice = readInt("Enter your choice: ", 0, 2);

            switch (choice) {
                case 1:
                    hospital.sortPatientsBySurname();
                    System.out.println("Patients sorted by surname.");
                    displayAllPatients();
                    break;
                case 2:
                    hospital.sortPatientsById();
                    System.out.println("Patients sorted by Patient ID.");
                    displayAllPatients();
                    break;
            }
        } while (choice != 0);
    }

    // ======================================================
    // Input helpers
    // ======================================================
    static int readInt(String prompt, int min, int max) {
        int value;
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                value = Integer.parseInt(input);
                if (value < min || value > max) {
                    System.out.println("Please enter a number between " + min + " and " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    static String readNonEmptyString(String prompt) {
        String value;
        while (true) {
            System.out.print(prompt);
            value = sc.nextLine().trim();
            if (value.isEmpty()) {
                System.out.println("This field cannot be empty. Please try again.");
                continue;
            }
            return value;
        }
    }
}

