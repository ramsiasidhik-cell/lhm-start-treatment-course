package uk.ac.uwl.lhm.ocl;

/**
 * Thrown when an OCL constraint (invariant, pre-condition or post-condition)
 * is broken at run time. The message carries the constraint id (e.g. "BR04")
 * and the OCL text so a failure can be traced straight back to the
 * business rule it protects.
 */
public class OclViolationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String ruleId;
    private final Ocl.Kind kind;

    public OclViolationException(String ruleId, Ocl.Kind kind, String oclText) {
        super("[" + ruleId + "] " + kind + " violated: " + oclText);
        this.ruleId = ruleId;
        this.kind = kind;
    }

    public String getRuleId() {
        return ruleId;
    }

    public Ocl.Kind getKind() {
        return kind;
    }
}
