package uk.ac.uwl.lhm.component;

/** Thrown when a patient, practitioner or course id does not exist. */
public class NotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }
}
