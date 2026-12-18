package uk.ac.uwl.lhm.model;

import java.math.BigDecimal;

/**
 * A consultation or check-up. baseFee is the price of a standard 30-minute slot.
 * fee = baseFee x (durationMins / 30)
 */
public class Consultation extends Service {

    public static final int STANDARD_SLOT_MINS = 30;

    private final int durationMins;

    public Consultation(String serviceId, String description, BigDecimal baseFee, int durationMins) {
        super(serviceId, description, baseFee);
        if (durationMins <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }
        this.durationMins = durationMins;
    }

    @Override
    public BigDecimal calculateFee() {
        return money(getBaseFee()
                .multiply(BigDecimal.valueOf(durationMins))
                .divide(BigDecimal.valueOf(STANDARD_SLOT_MINS), 4, java.math.RoundingMode.HALF_UP));
    }

    public int getDurationMins() {
        return durationMins;
    }
}
