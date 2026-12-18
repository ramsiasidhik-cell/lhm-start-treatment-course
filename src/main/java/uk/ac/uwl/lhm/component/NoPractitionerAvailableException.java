package uk.ac.uwl.lhm.component;

/**
 * Alternative flow A2: no practitioner is available. The caller offers the
 * patient the next available slot; if they decline, the use case ends.
 */
public class NoPractitionerAvailableException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NoPractitionerAvailableException() {
        super("No practitioner is available - offer the patient the next available slot");
    }
}
