package service;

import model.Inpatient;
import java.util.HashMap;
import java.util.Map;

public class BedManager {
    
    private String[][] wardLayout;
    private Map<String, Inpatient> bedAllocation;
    
    public BedManager() {
        wardLayout = new String[4][5];
        bedAllocation = new HashMap<>();
        
        int bedNumber = 1;
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 5; col++) {
                String bedId = String.format("B%02d", bedNumber);
                wardLayout[row][col] = bedId;
                bedAllocation.put(bedId, null);
                bedNumber++;
            }
        }
    }
    
    public boolean allocateBed(Inpatient patient) {
        if (patient == null) return false;
        
        for (Map.Entry<String, Inpatient> entry : bedAllocation.entrySet()) {
            if (entry.getValue() != null && 
                entry.getValue().getPatientId().equals(patient.getPatientId())) {
                return false;
            }
        }
        
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 5; col++) {
                String bedId = wardLayout[row][col];
                if (bedAllocation.get(bedId) == null) {
                    bedAllocation.put(bedId, patient);
                    patient.setBedNumber(bedId);
                    patient.setWardNumber(1);
                    return true;
                }
            }
        }
        return false;
    }
    
    public boolean releaseBed(String patientId) {
        for (Map.Entry<String, Inpatient> entry : bedAllocation.entrySet()) {
            if (entry.getValue() != null && 
                entry.getValue().getPatientId().equals(patientId)) {
                entry.setValue(null);
                return true;
            }
        }
        return false;
    }
    
    public void displayWardLayout() {
        System.out.println("\n=== WARD LAYOUT ===");
        System.out.println("Legend: [Bxx] = Available  [Pxx] = Occupied");
        System.out.println("---------------------------------------------");
        
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 5; col++) {
                String bedId = wardLayout[row][col];
                Inpatient patient = bedAllocation.get(bedId);
                if (patient == null) {
                    System.out.print("[" + bedId + "] ");
                } else {
                    String num = bedId.substring(1);
                    System.out.print("[P" + num + "] ");
                }
            }
            System.out.println();
        }
        System.out.println("---------------------------------------------");
    }
    
    public void displayAvailableBeds() {
        System.out.println("\n=== AVAILABLE BEDS ===");
        boolean found = false;
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 5; col++) {
                String bedId = wardLayout[row][col];
                if (bedAllocation.get(bedId) == null) {
                    System.out.print(bedId + " ");
                    found = true;
                }
            }
        }
        if (!found) System.out.println("No beds available.");
        else System.out.println();
    }
    
    public void displayOccupiedBeds() {
        System.out.println("\n=== OCCUPIED BEDS ===");
        boolean found = false;
        for (Map.Entry<String, Inpatient> entry : bedAllocation.entrySet()) {
            if (entry.getValue() != null) {
                Inpatient p = entry.getValue();
                System.out.println("Bed " + entry.getKey() + ": " + 
                                   p.getFirstName() + " " + p.getLastName() + 
                                   " (ID: " + p.getPatientId() + ")");
                found = true;
            }
        }
        if (!found) System.out.println("No beds occupied.");
    }
    
    public int getOccupiedBedCount() {
        int count = 0;
        for (Inpatient p : bedAllocation.values()) {
            if (p != null) count++;
        }
        return count;
    }
    
    public boolean areAllBedsOccupied() {
        return getOccupiedBedCount() >= 20;
    }
}