package uk.ac.uwl.lhm.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import uk.ac.uwl.lhm.ocl.Ocl;

/**
 * A patient's insurance cover. Insurers may add a surcharge on top of the estimate.
 * TreatmentCourse covered by InsurancePolicy - 0..* to 0..1.
 */
public class InsurancePolicy {

    /** Highest surcharge LHM accepts from an insurer (50%). */
    public static final BigDecimal MAX_SURCHARGE_RATE = new BigDecimal("0.50");

    private final String policyNo;
    private final String insurer;
    private final BigDecimal surchargeRate;
    private final LocalDate validUntil;

    public InsurancePolicy(String policyNo, String insurer, BigDecimal surchargeRate, LocalDate validUntil) {
        // BR12  context InsurancePolicy inv: self.surchargeRate >= 0 and self.surchargeRate <= 0.5
        Ocl.inv("BR12", surchargeRate != null
                        && surchargeRate.signum() >= 0
                        && surchargeRate.compareTo(MAX_SURCHARGE_RATE) <= 0,
                "self.surchargeRate >= 0 and self.surchargeRate <= 0.5");
        this.policyNo = policyNo;
        this.insurer = insurer;
        this.surchargeRate = surchargeRate;
        this.validUntil = validUntil;
    }

    public boolean isValid(LocalDate on) {
        return !on.isAfter(validUntil);
    }

    public BigDecimal calculateSurcharge(BigDecimal amount) {
        return amount.multiply(surchargeRate).setScale(2, RoundingMode.HALF_UP);
    }

    public String getPolicyNo() {
        return policyNo;
    }

    public String getInsurer() {
        return insurer;
    }

    public BigDecimal getSurchargeRate() {
        return surchargeRate;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }
}
