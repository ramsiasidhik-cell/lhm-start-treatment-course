package uk.ac.uwl.lhm.model;

/**
 * Life-cycle of a treatment course.
 * PENDING  - created, services being added and estimate being agreed
 * ACTIVE   - estimate agreed and treatment started (end state of this use case)
 * CANCELLED - patient declined the estimate (A1 alternative flow A3)
 * COMPLETED - final cost and completion date recorded (later use case, not modelled here)
 */
public enum CourseStatus {
    PENDING,
    ACTIVE,
    CANCELLED,
    COMPLETED
}
