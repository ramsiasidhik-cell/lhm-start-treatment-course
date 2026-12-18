package uk.ac.uwl.lhm.app;

import java.time.Clock;
import java.util.List;

import uk.ac.uwl.lhm.component.NoPractitionerAvailableException;
import uk.ac.uwl.lhm.model.Allergy;
import uk.ac.uwl.lhm.model.Practitioner;
import uk.ac.uwl.lhm.model.TreatmentCourse;
import uk.ac.uwl.lhm.ocl.OclViolationException;
import uk.ac.uwl.lhm.system.ILHMSystem;
import uk.ac.uwl.lhm.system.LHMSystemFactory;
import uk.ac.uwl.lhm.system.LHMSystemFactory.Assembly;

/**
 * Console demo of the Start Treatment Course use case.
 * No GUI is required by the brief, so each scenario prints its steps.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Assembly assembly = LHMSystemFactory.create(Clock.systemDefaultZone());
        SeedData.load(assembly);
        ILHMSystem lhm = assembly.system();      // the client only sees the interface

        System.out.println("=== Main success scenario + A1 + A4: Sara (history, insured) ===");
        List<Allergy> allergies = lhm.checkAllergies(SeedData.SARA_ID);
        System.out.println("Step 2.1 allergies on file: " + allergies);
        Practitioner p = lhm.allocatePractitioner(SeedData.SARA_ID);
        System.out.println("Step 3   contact practitioner: " + p);
        TreatmentCourse c1 = lhm.startTreatment(SeedData.SARA_ID, p.getPersonId());
        System.out.println("Step 4   estimate: GBP " + lhm.estimateCost(c1.getCourseId(), SeedData.standardPlan(), 6));
        lhm.agreeEstimate(c1.getCourseId());
        printCourse(c1);

        System.out.println("\n=== OCL BR08: flu jab blocked for Sara (Influenza allergy) ===");
        TreatmentCourse c2 = lhm.startTreatment(SeedData.SARA_ID, p.getPersonId());
        try {
            lhm.estimateCost(c2.getCourseId(), List.of(SeedData.fluVaccine("SV-3")), 1);
        } catch (OclViolationException e) {
            System.out.println("Rejected -> " + e.getMessage());
        }
        lhm.cancelCourse(c2.getCourseId());

        System.out.println("\n=== A3 (revise estimate) + A5 (insurer rejects): Omar ===");
        Practitioner p2 = lhm.allocatePractitioner(SeedData.OMAR_ID);
        TreatmentCourse c3 = lhm.startTreatment(SeedData.OMAR_ID, p2.getPersonId());
        System.out.println("First estimate:   GBP " + lhm.estimateCost(c3.getCourseId(), SeedData.standardPlan(), 6));
        c3.removeService("SV-2");   // patient rejects; practitioner drops the operation
        System.out.println("Revised estimate: GBP " + lhm.estimateCost(c3.getCourseId(), List.of(), 2));
        System.out.println("Insurance claim: " + lhm.processInsuranceClaim(c3.getCourseId()) + " (patient self-pays)");
        lhm.agreeEstimate(c3.getCourseId());
        printCourse(c3);

        System.out.println("\n=== New walk-in patient: Lucy (no history, self-pay) ===");
        System.out.println("Allergies on file: " + lhm.checkAllergies(SeedData.LUCY_ID));
        Practitioner p3 = lhm.allocatePractitioner(SeedData.LUCY_ID);
        TreatmentCourse c4 = lhm.startTreatment(SeedData.LUCY_ID, p3.getPersonId());
        lhm.estimateCost(c4.getCourseId(), List.of(SeedData.hepBVaccine("SV-4")), 1);
        lhm.agreeEstimate(c4.getCourseId());
        printCourse(c4);

        System.out.println("\n=== A2: no practitioner available ===");
        try {
            while (true) {   // fill every caseload
                Practitioner next = lhm.allocatePractitioner(SeedData.LUCY_ID);
                lhm.startTreatment(SeedData.LUCY_ID, next.getPersonId());
            }
        } catch (NoPractitionerAvailableException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n=== Site manager: full list of treatment courses ===");
        lhm.listCourses().forEach(c -> System.out.printf("%s  %-14s %-16s %-9s GBP %s%n",
                c.getCourseId(), c.getPatient().getName(), c.getContactPractitioner().getName(),
                c.getStatus(), c.getTotalPayable()));
    }

    private static void printCourse(TreatmentCourse c) {
        System.out.println("Course " + c.getCourseId() + ": " + c.getStatus()
                + ", start " + c.getStartDate()
                + ", estimate GBP " + c.getEstimatedCost()
                + ", surcharge GBP " + c.getSurcharge()
                + ", total GBP " + c.getTotalPayable()
                + ", notifications sent: " + c.getNotifications().size());
    }
}
