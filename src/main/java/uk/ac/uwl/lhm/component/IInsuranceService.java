package uk.ac.uwl.lhm.component;

import java.time.LocalDate;

import uk.ac.uwl.lhm.model.TreatmentCourse;

/** Provided interface of InsuranceManager (A1 Task 5). */
public interface IInsuranceService {

    /** Outcome of an insurance check (A1 alternative flows A4 and A5). */
    enum ClaimResult { APPROVED, NOT_INSURED, REJECTED }

    ClaimResult processInsuranceClaim(TreatmentCourse course, LocalDate today);
}
