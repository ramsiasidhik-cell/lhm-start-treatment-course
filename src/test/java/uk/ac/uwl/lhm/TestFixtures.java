package uk.ac.uwl.lhm;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import uk.ac.uwl.lhm.model.Channel;
import uk.ac.uwl.lhm.model.Patient;
import uk.ac.uwl.lhm.model.Practitioner;

/** Shared test data. A fixed clock makes every date-based test repeatable. */
public final class TestFixtures {

    public static final LocalDate TODAY = LocalDate.of(2026, 12, 1);
    public static final Clock FIXED_CLOCK =
            Clock.fixed(TODAY.atStartOfDay(ZoneId.of("Europe/London")).toInstant(), ZoneId.of("Europe/London"));

    private TestFixtures() {
    }

    public static Patient patient(String id) {
        return new Patient(id, "Test Patient " + id, LocalDate.of(1990, 1, 1),
                "patient" + id + "@mail.example", Channel.EMAIL, TODAY);
    }

    public static Practitioner practitioner(String id, boolean onDuty, int maxCaseload) {
        return new Practitioner(id, "Dr Test " + id, LocalDate.of(1980, 1, 1),
                "dr" + id + "@lhm.example", Channel.EMAIL, "ST-" + id, "General Practice", onDuty, maxCaseload);
    }

    public static BigDecimal gbp(String amount) {
        return new BigDecimal(amount);
    }
}
