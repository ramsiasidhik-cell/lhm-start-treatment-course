package uk.ac.uwl.lhm.component;

import java.time.LocalDate;

import uk.ac.uwl.lhm.model.Channel;

/**
 * Data the patient supplies when requesting an appointment (walk-in or online).
 * A Java record: immutable, with equals/hashCode/toString generated.
 */
public record PatientDetails(String name, LocalDate dateOfBirth, String contactInfo, Channel preferredChannel) {
}
