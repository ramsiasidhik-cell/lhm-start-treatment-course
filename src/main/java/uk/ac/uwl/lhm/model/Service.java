package uk.ac.uwl.lhm.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

import uk.ac.uwl.lhm.ocl.Ocl;

/**
 * Anything that is charged within a treatment course.
 *
 * <p>Abstraction + polymorphism: {@link #calculateFee()} is abstract here and
 * overridden by Operation, Consultation and Vaccination, so a course can total
 * its fees without knowing which kind of service each one is.
 */
public abstract class Service {

    private final String serviceId;
    private final String description;
    private final BigDecimal baseFee;

    protected Service(String serviceId, String description, BigDecimal baseFee) {
        // BR07  context Service inv: self.baseFee >= 0
        Ocl.inv("BR07", baseFee != null && baseFee.signum() >= 0, "self.baseFee >= 0");
        this.serviceId = serviceId;
        this.description = description;
        this.baseFee = baseFee;
    }

    /** Each kind of service works out its own fee. */
    public abstract BigDecimal calculateFee();

    /** Money is always rounded to 2 decimal places, half-up. */
    protected static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public String getServiceId() {
        return serviceId;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getBaseFee() {
        return baseFee;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + serviceId + ", " + description
                + ", fee=" + calculateFee() + "]";
    }
}
