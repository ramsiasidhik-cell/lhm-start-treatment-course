package uk.ac.uwl.lhm.component;

import java.time.LocalDate;
import java.util.Optional;

import uk.ac.uwl.lhm.model.InsurancePolicy;
import uk.ac.uwl.lhm.model.TreatmentCourse;

/**
 * Checks cover and applies any surcharge (A1 component InsuranceManager).
 * In production this would call the insurer's web service (A1 assumption 5);
 * here the policy's own validity date stands in for the insurer's answer.
 */
public class InsuranceManager implements IInsuranceService {

    @Override
    public ClaimResult processInsuranceClaim(TreatmentCourse course, LocalDate today) {
        if (!course.getPatient().isInsured()) {
            return ClaimResult.NOT_INSURED;                 // self-pay, extend not triggered
        }
        Optional<InsurancePolicy> valid = course.getPatient().findValidPolicy(today);
        if (valid.isEmpty()) {
            return ClaimResult.REJECTED;                    // A5: insurer rejects -> patient self-pays
        }
        course.applyInsurance(valid.get(), today);          // A4: surcharge added (BR13 checked inside)
        return ClaimResult.APPROVED;
    }
}
