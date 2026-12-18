package uk.ac.uwl.lhm.model;

import java.util.Objects;

/** One allergy recorded on a medical record. Immutable value object. */
public final class Allergy {

    /** How serious the reaction is. */
    public enum Severity { MILD, MODERATE, SEVERE }

    private final String substance;
    private final Severity severity;

    public Allergy(String substance, Severity severity) {
        if (substance == null || substance.isBlank()) {
            throw new IllegalArgumentException("Substance cannot be empty");
        }
        this.substance = substance;
        this.severity = Objects.requireNonNull(severity, "severity");
    }

    public String getSubstance() {
        return substance;
    }

    public Severity getSeverity() {
        return severity;
    }

    @Override
    public String toString() {
        return substance + " (" + severity + ")";
    }
}
