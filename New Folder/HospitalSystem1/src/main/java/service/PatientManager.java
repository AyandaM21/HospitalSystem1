
package service;

import model.Inpatient;
import model.Patient;
import model.PatientCategory;
import java.util.*;

public class PatientManager {
    private Map<String, Patient> patients;
    private BedManager bedManager;

    public PatientManager(BedManager bedManager) {
        this.patients = new HashMap<>();
        this.bedManager = bedManager;
    }

    public boolean registerPatient(Patient patient) {
        if (patients.containsKey(patient.getPatientId())) {
            System.out.println("Error: Patient ID already exists!");
            return false;
        }
        if (patient.getCategory() == PatientCategory.INPATIENT) {
            Inpatient inpatient = (Inpatient) patient;
            boolean bedAllocated = bedManager.allocateBed(inpatient);
            if (!bedAllocated) {
                System.out.println("Error: No beds available for inpatient.");
                return false;
            }
        }
        patients.put(patient.getPatientId(), patient);
        System.out.println("Patient registered successfully!");
        return true;
    }

    public Patient searchPatient(String patientId) {
        return patients.get(patientId);
    }

    public boolean updatePatient(String patientId, Patient updatedPatient) {
        if (!patients.containsKey(patientId)) {
            System.out.println("Error: Patient not found.");
            return false;
        }
        Patient existing = patients.get(patientId);

        if (updatedPatient.getCategory() == PatientCategory.INPATIENT) {
            Inpatient inpatient = (Inpatient) updatedPatient;
            boolean hasBed = false;
            if (existing instanceof Inpatient) {
                Inpatient existingInpatient = (Inpatient) existing;
                if (existingInpatient.getBedNumber() != null && !existingInpatient.getBedNumber().isEmpty()) {
                    hasBed = true;
                }
            }
            if (!hasBed) {
                boolean bedAllocated = bedManager.allocateBed(inpatient);
                if (!bedAllocated) {
                    System.out.println("Error: No beds available for inpatient.");
                    return false;
                }
            }
        } else {
            if (existing instanceof Inpatient) {
                bedManager.releaseBed(patientId);
            }
        }

        patients.put(patientId, updatedPatient);
        System.out.println("Patient updated successfully!");
        return true;
    }

    public boolean deletePatient(String patientId) {
        if (!patients.containsKey(patientId)) {
            System.out.println("Error: Patient not found.");
            return false;
        }
        Patient patient = patients.get(patientId);
        if (patient instanceof Inpatient) {
            bedManager.releaseBed(patientId);
        }
        patients.remove(patientId);
        System.out.println("Patient deleted successfully!");
        return true;
    }

    public void displayAllPatients() {
        if (patients.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }
        System.out.println("\n=== ALL REGISTERED PATIENTS ===");
        System.out.println("ID      | Name                | Age | Gender | Condition           | Category   | Bed");
        System.out.println("--------|---------------------|-----|--------|---------------------|------------|-----");
        for (Patient patient : patients.values()) {
            if (patient instanceof Inpatient) {
                Inpatient ip = (Inpatient) patient;
                String bed = (ip.getBedNumber() != null && !ip.getBedNumber().isEmpty()) ? ip.getBedNumber() : "N/A";
                System.out.println(ip.getPatientId() + " | " +
                                   ip.getFirstName() + " " + ip.getLastName() + " | " +
                                   ip.getAge() + " | " + ip.getGender() + " | " +
                                   ip.getMedicalCondition() + " | " +
                                   ip.getCategory().getDisplayName() + " | " + bed);
            } else {
                System.out.println(patient.getPatientId() + " | " +
                                   patient.getFirstName() + " " + patient.getLastName() + " | " +
                                   patient.getAge() + " | " + patient.getGender() + " | " +
                                   patient.getMedicalCondition() + " | " +
                                   patient.getCategory().getDisplayName() + " | N/A");
            }
        }
    }

    public int getTotalPatientCount() {
        return patients.size();
    }

    public boolean patientIdExists(String patientId) {
        return patients.containsKey(patientId);
    }

    public List<Patient> getPatientsSortedBySurname() {
        List<Patient> list = new ArrayList<>(patients.values());
        list.sort(Comparator.comparing(Patient::getLastName));
        return list;
    }

    public List<Patient> getPatientsSortedById() {
        List<Patient> list = new ArrayList<>(patients.values());
        list.sort(Comparator.comparing(Patient::getPatientId));
        return list;
    }
}