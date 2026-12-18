package uk.ac.uwl.lhm.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static uk.ac.uwl.lhm.TestFixtures.gbp;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import uk.ac.uwl.lhm.ocl.OclViolationException;

/** Unit tests for the Service hierarchy - checks inheritance and polymorphic calculateFee(). */
class ServiceFeeTest {

    @ParameterizedTest(name = "complexity {0} -> GBP {1}")
    @CsvSource({ "1, 1000.00", "2, 1500.00", "3, 2000.00", "5, 3000.00" })
    @DisplayName("Operation fee rises by 50% of the base fee per complexity level")
    void operationFeeDependsOnComplexity(int complexity, String expected) {
        Operation op = new Operation("S1", "Test op", gbp("1000.00"), complexity);
        assertEquals(gbp(expected), op.calculateFee());
    }

    @ParameterizedTest(name = "{0} minutes -> GBP {1}")
    @CsvSource({ "30, 120.00", "45, 180.00", "15, 60.00", "20, 80.00" })
    @DisplayName("Consultation fee is pro-rata on a 30 minute slot")
    void consultationFeeIsProRata(int minutes, String expected) {
        Consultation c = new Consultation("S2", "Check-up", gbp("120.00"), minutes);
        assertEquals(gbp(expected), c.calculateFee());
    }

    @Test
    @DisplayName("Vaccination fee = base fee + variable additional fee")
    void vaccinationAddsAdditionalFee() {
        Vaccination v = new Vaccination("S3", "Flu jab", gbp("25.00"), "Influenza", gbp("15.00"));
        assertEquals(gbp("40.00"), v.calculateFee());
    }

    @Test
    @DisplayName("Polymorphism: a list of Service totals without knowing each subtype")
    void polymorphicTotal() {
        List<Service> services = List.of(
                new Operation("A", "op", gbp("1000.00"), 1),
                new Consultation("B", "consult", gbp("120.00"), 30),
                new Vaccination("C", "jab", gbp("25.00"), "Influenza", gbp("15.00")));
        BigDecimal total = services.stream().map(Service::calculateFee).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(gbp("1160.00"), total);
    }

    @Test
    @DisplayName("BR07: a negative base fee breaks the OCL invariant")
    void negativeBaseFeeViolatesBR07() {
        OclViolationException e = assertThrows(OclViolationException.class,
                () -> new Consultation("X", "bad", gbp("-1.00"), 30));
        assertEquals("BR07", e.getRuleId());
    }

    @Test
    @DisplayName("Operation complexity outside 1..5 is rejected")
    void invalidComplexityRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Operation("X", "bad", gbp("10.00"), 6));
        assertThrows(IllegalArgumentException.class, () -> new Operation("X", "bad", gbp("10.00"), 0));
    }
}
