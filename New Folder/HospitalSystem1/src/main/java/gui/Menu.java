package gui;

import model.*;
import service.*;
import java.util.Scanner;

public class Menu {
    private PatientManager patientManager;
    private BedManager bedManager;
    private Scanner scanner;

    public Menu() {
        bedManager = new BedManager();
        patientManager = new PatientManager(bedManager);
        scanner = new Scanner(System.in);
    }

    public void start() {
        while (true) {
            System.out.println("\n===== MEDICARE HOSPITAL SYSTEM =====");
            System.out.println("1. Patient Management");
            System.out.println("2. Bed Management");
            System.out.println("3. Reports");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    patientMenu();
                    break;
                case 2:
                    bedMenu();
                    break;
                case 3:
                    reportsMenu();
                    break;
                case 4:
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void patientMenu() {
        while (true) {
            System.out.println("\n--- Patient Management ---");
            System.out.println("1. Register Patient");
            System.out.println("2. Search Patient");
            System.out.println("3. Update Patient");
            System.out.println("4. Delete Patient");
            System.out.println("5. Display All Patients");
            System.out.println("6. Back to Main");
            System.out.print("Choose: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    registerPatient();
                    break;
                case 2:
                    searchPatient();
                    break;
                case 3:
                    updatePatient();
                    break;
                case 4:
                    deletePatient();
                    break;
                case 5:
                    patientManager.displayAllPatients();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void bedMenu() {
        while (true) {
            System.out.println("\n--- Bed Management ---");
            System.out.println("1. Display Ward Layout");
            System.out.println("2. Display Available Beds");
            System.out.println("3. Display Occupied Beds");
            System.out.println("4. Release Bed (Discharge)");
            System.out.println("5. Back to Main");
            System.out.print("Choose: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    bedManager.displayWardLayout();
                    break;
                case 2:
                    bedManager.displayAvailableBeds();
                    break;
                case 3:
                    bedManager.displayOccupiedBeds();
                    break;
                case 4:
                    releaseBed();
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void reportsMenu() {
        while (true) {
            System.out.println("\n--- Reports ---");
            System.out.println("1. All Patients");
            System.out.println("2. Available Beds");
            System.out.println("3. Occupied Beds");
            System.out.println("4. Total Patients");
            System.out.println("5. Total Occupied Beds");
            System.out.println("6. Occupancy Percentage");
            System.out.println("7. Sort by Surname");
            System.out.println("8. Sort by ID");
            System.out.println("9. Back to Main");
            System.out.print("Choose: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    patientManager.displayAllPatients();
                    break;
                case 2:
                    bedManager.displayAvailableBeds();
                    break;
                case 3:
                    bedManager.displayOccupiedBeds();
                    break;
                case 4:
                    System.out.println("Total patients: " + patientManager.getTotalPatientCount());
                    break;
                case 5:
                    System.out.println("Occupied beds: " + bedManager.getOccupiedBedCount());
                    break;
                case 6:
                    double perc = (bedManager.getOccupiedBedCount() / 20.0) * 100;
                    System.out.printf("Occupancy: %.1f%%\n", perc);
                    break;
                case 7:
                    patientManager.getPatientsSortedBySurname().forEach(System.out::println);
                    break;
                case 8:
                    patientManager.getPatientsSortedById().forEach(System.out::println);
                    break;
                case 9:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // ---- Patient Operations ----

    private void registerPatient() {
        System.out.println("\n--- Register New Patient ---");
        System.out.print("Patient ID: ");
        String id = scanner.nextLine().trim();
        if (patientManager.patientIdExists(id)) {
            System.out.println("ID already exists.");
            return;
        }
        System.out.print("First Name: ");
        String fname = scanner.nextLine().trim();
        System.out.print("Last Name: ");
        String lname = scanner.nextLine().trim();
        System.out.print("Age: ");
        int age = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Gender: ");
        String gender = scanner.nextLine().trim();
        System.out.print("Medical Condition: ");
        String condition = scanner.nextLine().trim();
        System.out.println("Category (1=Inpatient, 2=Outpatient, 3=Emergency): ");
        int cat = scanner.nextInt();
        scanner.nextLine();

        Patient patient;
        if (cat == 1) {
            patient = new Inpatient(id, fname, lname, age, gender, condition, 1, "");
        } else if (cat == 2) {
            patient = new Patient(id, fname, lname, age, gender, condition, PatientCategory.OUTPATIENT);
        } else if (cat == 3) {
            patient = new Patient(id, fname, lname, age, gender, condition, PatientCategory.EMERGENCY);
        } else {
            System.out.println("Invalid category.");
            return;
        }

        if (patientManager.registerPatient(patient)) {
            if (patient instanceof Inpatient) {
                Inpatient ip = (Inpatient) patient;
                System.out.println("Bed allocated: " + ip.getBedNumber());
            }
        }
    }

    private void searchPatient() {
        System.out.print("Enter Patient ID to search: ");
        String id = scanner.nextLine().trim();
        Patient p = patientManager.searchPatient(id);
        if (p == null) {
            System.out.println("Patient not found.");
        } else {
            p.displayDetails();
        }
    }

    private void updatePatient() {
        System.out.print("Enter Patient ID to update: ");
        String id = scanner.nextLine().trim();
        Patient existing = patientManager.searchPatient(id);
        if (existing == null) {
            System.out.println("Patient not found.");
            return;
        }
        System.out.println("Enter new details (leave blank to keep current):");
        System.out.print("First Name (" + existing.getFirstName() + "): ");
        String fname = scanner.nextLine().trim();
        if (fname.isEmpty()) fname = existing.getFirstName();
        System.out.print("Last Name (" + existing.getLastName() + "): ");
        String lname = scanner.nextLine().trim();
        if (lname.isEmpty()) lname = existing.getLastName();
        System.out.print("Age (" + existing.getAge() + "): ");
        String ageStr = scanner.nextLine().trim();
        int age = ageStr.isEmpty() ? existing.getAge() : Integer.parseInt(ageStr);
        System.out.print("Gender (" + existing.getGender() + "): ");
        String gender = scanner.nextLine().trim();
        if (gender.isEmpty()) gender = existing.getGender();
        System.out.print("Medical Condition (" + existing.getMedicalCondition() + "): ");
        String condition = scanner.nextLine().trim();
        if (condition.isEmpty()) condition = existing.getMedicalCondition();
        System.out.println("Category (1=Inpatient,2=Outpatient,3=Emergency, 0=keep current): ");
        int cat = scanner.nextInt();
        scanner.nextLine();

        Patient updated;
        if (cat == 0) {
            // keep same category
            if (existing instanceof Inpatient) {
                Inpatient ip = (Inpatient) existing;
                updated = new Inpatient(id, fname, lname, age, gender, condition, ip.getWardNumber(), ip.getBedNumber());
            } else {
                updated = new Patient(id, fname, lname, age, gender, condition, existing.getCategory());
            }
        } else if (cat == 1) {
            updated = new Inpatient(id, fname, lname, age, gender, condition, 1, "");
        } else if (cat == 2) {
            updated = new Patient(id, fname, lname, age, gender, condition, PatientCategory.OUTPATIENT);
        } else if (cat == 3) {
            updated = new Patient(id, fname, lname, age, gender, condition, PatientCategory.EMERGENCY);
        } else {
            System.out.println("Invalid category.");
            return;
        }
        patientManager.updatePatient(id, updated);
    }

    private void deletePatient() {
        System.out.print("Enter Patient ID to delete: ");
        String id = scanner.nextLine().trim();
        Patient p = patientManager.searchPatient(id);
        if (p == null) {
            System.out.println("Patient not found.");
            return;
        }
        System.out.print("Are you sure? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("y")) {
            patientManager.deletePatient(id);
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void releaseBed() {
        System.out.print("Enter Patient ID to discharge: ");
        String id = scanner.nextLine().trim();
        Patient p = patientManager.searchPatient(id);
        if (p == null) {
            System.out.println("Patient not found.");
            return;
        }
        if (!(p instanceof Inpatient)) {
            System.out.println("This patient is not an inpatient.");
            return;
        }
        if (bedManager.releaseBed(id)) {
            System.out.println("Bed released.");
        } else {
            System.out.println("Release failed.");
        }
    }
}