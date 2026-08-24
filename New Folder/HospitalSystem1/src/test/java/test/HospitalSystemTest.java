package test;

import java.util.List;
import model.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.*;

public class HospitalSystemTest {

    private PatientManager patientManager;
    private BedManager bedManager;

    @BeforeEach
    void setUp() {
        bedManager = new BedManager();
        patientManager = new PatientManager(bedManager);
    }

    @Test
    void testRegisterPatient() {
        Patient p = new Patient("P001", "John", "Doe", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        assertTrue(patientManager.registerPatient(p));
        assertNotNull(patientManager.searchPatient("P001"));
    }

    @Test
    void testSearchPatient() {
        Patient p = new Patient("P002", "Jane", "Smith", 25, "Female", "Cold", PatientCategory.OUTPATIENT);
        patientManager.registerPatient(p);
        Patient found = patientManager.searchPatient("P002");
        assertNotNull(found);
        assertEquals("Jane", found.getFirstName());
    }

    @Test
    void testUpdatePatient() {
        Patient p = new Patient("P003", "Bob", "Johnson", 40, "Male", "Back Pain", PatientCategory.OUTPATIENT);
        patientManager.registerPatient(p);
        Patient updated = new Patient("P003", "Robert", "Johnson", 41, "Male", "Severe Back Pain", PatientCategory.OUTPATIENT);
        assertTrue(patientManager.updatePatient("P003", updated));
        Patient found = patientManager.searchPatient("P003");
        assertEquals("Robert", found.getFirstName());
        assertEquals(41, found.getAge());
    }

    @Test
    void testDeletePatient() {
        Patient p = new Patient("P004", "Alice", "Williams", 35, "Female", "Headache", PatientCategory.OUTPATIENT);
        patientManager.registerPatient(p);
        assertTrue(patientManager.deletePatient("P004"));
        assertNull(patientManager.searchPatient("P004"));
    }

    @Test
    void testAllocateBed() {
        Inpatient inpatient = new Inpatient("P005", "Tom", "Brown", 50, "Male", "Surgery", 1, "");
        patientManager.registerPatient(inpatient);
        assertNotNull(inpatient.getBedNumber());
        assertEquals(1, bedManager.getOccupiedBedCount());
    }

    @Test
    void testReleaseBed() {
        Inpatient inpatient = new Inpatient("P006", "Sarah", "Davis", 28, "Female", "Fracture", 1, "");
        patientManager.registerPatient(inpatient);
        assertTrue(bedManager.releaseBed("P006"));
        assertEquals(0, bedManager.getOccupiedBedCount());
    }

    @Test
    void testPreventDuplicatePatientIds() {
        Patient p1 = new Patient("P007", "Mike", "Wilson", 45, "Male", "Diabetes", PatientCategory.OUTPATIENT);
        Patient p2 = new Patient("P007", "Mike", "Wilson", 45, "Male", "Diabetes", PatientCategory.OUTPATIENT);
        assertTrue(patientManager.registerPatient(p1));
        assertFalse(patientManager.registerPatient(p2));
    }

    @Test
    void testPreventAllocatingOccupiedBed() {
        for (int i = 1; i <= 20; i++) {
            String id = String.format("P%03d", i);
            Inpatient inpatient = new Inpatient(id, "Patient", String.valueOf(i), 30, "Male", "Condition", 1, "");
            patientManager.registerPatient(inpatient);
        }
        Inpatient extra = new Inpatient("P021", "Extra", "Patient", 40, "Male", "Condition", 1, "");
        assertFalse(patientManager.registerPatient(extra));
        assertEquals(20, bedManager.getOccupiedBedCount());
    }

    @Test
    void testSortPatientsBySurname() {
        Patient p1 = new Patient("P010", "John", "Adams", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        Patient p2 = new Patient("P011", "Carol", "Oboku", 25, "Female", "Cold", PatientCategory.OUTPATIENT);
        Patient p3 = new Patient("P012", "Bob", "Smith", 35, "Male", "Fever", PatientCategory.OUTPATIENT);
        patientManager.registerPatient(p1);
        patientManager.registerPatient(p2);
        patientManager.registerPatient(p3);
        List<Patient> sorted = patientManager.getPatientsSortedBySurname();
        assertEquals("Adams", sorted.get(0).getLastName());
        assertEquals("Oboku", sorted.get(1).getLastName());
        assertEquals("Smith", sorted.get(2).getLastName());
    }

    @Test
    void testSortPatientsById() {
        Patient p1 = new Patient("P010", "John", "Adams", 30, "Male", "Flu", PatientCategory.OUTPATIENT);
        Patient p2 = new Patient("P005", "Carol", "Obuku", 25, "Female", "Cold", PatientCategory.OUTPATIENT);
        Patient p3 = new Patient("P012", "Bob", "Smith", 35, "Male", "Fever", PatientCategory.OUTPATIENT);
        patientManager.registerPatient(p1);
        patientManager.registerPatient(p2);
        patientManager.registerPatient(p3);
        List<Patient> sorted = patientManager.getPatientsSortedById();
        assertEquals("P005", sorted.get(0).getPatientId());
        assertEquals("P010", sorted.get(1).getPatientId());
        assertEquals("P012", sorted.get(2).getPatientId());
    }
}