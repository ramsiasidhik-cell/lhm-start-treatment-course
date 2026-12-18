package uk.ac.uwl.lhm.model;

import java.math.BigDecimal;

/**
 * A surgical operation. The fee rises with complexity (1 = simple ... 5 = major),
 * because complex operations involve more surgeons and consultants.
 * fee = baseFee x (1 + 0.5 x (complexity - 1))
 */
public class Operation extends Service {

    public static final int MIN_COMPLEXITY = 1;
    public static final int MAX_COMPLEXITY = 5;

    private final int complexity;

    public Operation(String serviceId, String description, BigDecimal baseFee, int complexity) {
        super(serviceId, description, baseFee);
        if (complexity < MIN_COMPLEXITY || complexity > MAX_COMPLEXITY) {
            throw new IllegalArgumentException("Complexity must be between 1 and 5");
        }
        this.complexity = complexity;
    }

    @Override
    public BigDecimal calculateFee() {
        BigDecimal multiplier = BigDecimal.ONE
                .add(new BigDecimal("0.5").multiply(BigDecimal.valueOf(complexity - 1L)));
        return money(getBaseFee().multiply(multiplier));
    }

    public int getComplexity() {
        return complexity;
    }
}
