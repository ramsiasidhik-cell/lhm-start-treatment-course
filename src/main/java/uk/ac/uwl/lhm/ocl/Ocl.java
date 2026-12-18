package uk.ac.uwl.lhm.ocl;

/**
 * Small helper that turns OCL constraints into executable checks.
 *
 * <p>Each OCL statement in the report maps to one call:
 * <pre>
 *   context TreatmentCourse::start()
 *   pre:  self.costAgreed = true          ->  Ocl.pre("BR11", costAgreed, "...")
 *   post: self.status = CourseStatus::ACTIVE  ->  Ocl.post("BR11", status == ACTIVE, "...")
 *   inv:  self.estimatedCost >= 0         ->  Ocl.inv("BR07", ..., "...")
 * </pre>
 * Keeping the rule id and the OCL text together means a failing check
 * always reports exactly which business rule was broken.
 */
public final class Ocl {

    /** The three kinds of OCL constraint used in the design. */
    public enum Kind { PRE, POST, INV }

    private Ocl() {
        // utility class - not instantiated
    }

    public static void pre(String ruleId, boolean condition, String oclText) {
        check(ruleId, Kind.PRE, condition, oclText);
    }

    public static void post(String ruleId, boolean condition, String oclText) {
        check(ruleId, Kind.POST, condition, oclText);
    }

    public static void inv(String ruleId, boolean condition, String oclText) {
        check(ruleId, Kind.INV, condition, oclText);
    }

    private static void check(String ruleId, Kind kind, boolean condition, String oclText) {
        if (!condition) {
            throw new OclViolationException(ruleId, kind, oclText);
        }
    }
}
