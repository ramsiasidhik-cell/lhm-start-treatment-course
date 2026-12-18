package uk.ac.uwl.lhm.model;

import java.math.BigDecimal;

/**
 * A vaccination. The case study says vaccinations carry "a variable additional fee",
 * so fee = baseFee + additionalFee.
 */
public class Vaccination extends Service {

    private final String vaccineType;
    private final BigDecimal additionalFee;

    public Vaccination(String serviceId, String description, BigDecimal baseFee,
                       String vaccineType, BigDecimal additionalFee) {
        super(serviceId, description, baseFee);
        if (vaccineType == null || vaccineType.isBlank()) {
            throw new IllegalArgumentException("Vaccine type cannot be empty");
        }
        if (additionalFee == null || additionalFee.signum() < 0) {
            throw new IllegalArgumentException("Additional fee cannot be negative");
        }
        this.vaccineType = vaccineType;
        this.additionalFee = additionalFee;
    }

    @Override
    public BigDecimal calculateFee() {
        return money(getBaseFee().add(additionalFee));
    }

    public String getVaccineType() {
        return vaccineType;
    }

    public BigDecimal getAdditionalFee() {
        return additionalFee;
    }
}
