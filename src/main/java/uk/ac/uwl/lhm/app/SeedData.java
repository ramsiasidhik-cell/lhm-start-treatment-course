package uk.ac.uwl.lhm.app;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import uk.ac.uwl.lhm.component.PatientDetails;
import uk.ac.uwl.lhm.model.Allergy;
import uk.ac.uwl.lhm.model.Channel;
import uk.ac.uwl.lhm.model.Consultation;
import uk.ac.uwl.lhm.model.InsurancePolicy;
import uk.ac.uwl.lhm.model.Operation;
import uk.ac.uwl.lhm.model.Patient;
import uk.ac.uwl.lhm.model.Practitioner;
import uk.ac.uwl.lhm.model.Service;
import uk.ac.uwl.lhm.model.Vaccination;
import uk.ac.uwl.lhm.system.LHMSystemFactory.Assembly;

/**
 * Seed / test data for the demo and the integration tests.
 * All people, insurers and policy numbers are invented for testing.
 */
public final class SeedData {

    // ids are assigned in registration order, so they are predictable
    public static final String SARA_ID = "P001";    // existing patient, history + allergy, valid insurance
    public static final String OMAR_ID = "P002";    // existing patient, expired insurance (A5)
    public static final String LUCY_ID = "P003";    // new walk-in patient, no history, self-pay

    private SeedData() {
    }

    public static void load(Assembly a) {
        // --- practitioners: the first is off duty, so the allocation loop has to move on ---
        a.practitioners().addPractitioner(new Practitioner("S001", "Dr Amira Khan", LocalDate.of(1979, 3, 14),
                "amira.khan@lhm.example", Channel.EMAIL, "ST-101", "General Surgery", false, 5));
        a.practitioners().addPractitioner(new Practitioner("S002", "Dr James Okafor", LocalDate.of(1984, 7, 2),
                "james.okafor@lhm.example", Channel.EMAIL, "ST-102", "General Practice", true, 3));
        a.practitioners().addPractitioner(new Practitioner("S003", "Dr Lena Novak", LocalDate.of(1990, 11, 23),
                "+447700900123", Channel.SMS, "ST-103", "Immunology", true, 2));

        // --- patients -----------------------------------------------------------------------
        Patient sara = a.system().registerPatient(new PatientDetails("Sara Ahmed",
                LocalDate.of(1995, 5, 10), "sara.ahmed@mail.example", Channel.EMAIL));
        sara.getMedicalRecord().addEntry("2024-02-11 Appendectomy - recovered fully");
        sara.getMedicalRecord().addAllergy(new Allergy("Penicillin", Allergy.Severity.SEVERE));
        sara.getMedicalRecord().addAllergy(new Allergy("Influenza", Allergy.Severity.MODERATE));
        sara.addPolicy(new InsurancePolicy("THI-55021", "Thames Health Insurance",
                new BigDecimal("0.10"), LocalDate.of(2027, 12, 31)));

        Patient omar = a.system().registerPatient(new PatientDetails("Omar Haddad",
                LocalDate.of(1971, 9, 30), "+447700900456", Channel.SMS));
        omar.getMedicalRecord().addEntry("2023-08-19 Knee arthroscopy");
        omar.addPolicy(new InsurancePolicy("CMC-10992", "Capital Medical Cover",
                new BigDecimal("0.15"), LocalDate.of(2025, 6, 30)));     // expired

        a.system().registerPatient(new PatientDetails("Lucy Brennan",
                LocalDate.of(2001, 1, 18), "lucy.brennan@mail.example", Channel.EMAIL));
    }

    // --- service catalogue helpers (new objects each call: a course owns its services) ---

    public static Consultation consultation(String id) {
        return new Consultation(id, "Initial consultation", new BigDecimal("120.00"), 45);
    }

    public static Operation kneeOperation(String id) {
        return new Operation(id, "Knee ligament repair", new BigDecimal("2400.00"), 3);
    }

    public static Vaccination fluVaccine(String id) {
        return new Vaccination(id, "Seasonal flu jab", new BigDecimal("25.00"), "Influenza", new BigDecimal("15.00"));
    }

    public static Vaccination hepBVaccine(String id) {
        return new Vaccination(id, "Hepatitis B jab", new BigDecimal("40.00"), "Hepatitis B", new BigDecimal("20.00"));
    }

    public static List<Service> standardPlan() {
        return List.of(consultation("SV-1"), kneeOperation("SV-2"));
    }
}
