package uk.ac.uwl.lhm.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * A patient's history and allergies. Owned by exactly one Patient (composition).
 * MedicalRecord owns Allergy - 1 to 0..*.
 */
public class MedicalRecord {

    private final String recordId;
    private final List<String> entries = new ArrayList<>();
    private final List<Allergy> allergies = new ArrayList<>();   // 0..*

    MedicalRecord(String recordId) {   // package-private: only Patient creates a record
        this.recordId = recordId;
    }

    public void addEntry(String entry) {
        if (entry == null || entry.isBlank()) {
            throw new IllegalArgumentException("History entry cannot be empty");
        }
        entries.add(entry);
    }

    public void addAllergy(Allergy allergy) {
        allergies.add(allergy);
    }

    public List<Allergy> getAllergies() {
        return Collections.unmodifiableList(allergies);
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    /** Extend condition from A1: Check Allergies & History runs only when history exists. */
    public boolean hasHistory() {
        return !entries.isEmpty() || !allergies.isEmpty();
    }

    /** Navigation helper used by OCL BR08: allergies->exists(a | a.substance = x). */
    public Optional<Allergy> findAllergyTo(String substance) {
        return allergies.stream()
                .filter(a -> a.getSubstance().equalsIgnoreCase(substance))
                .findFirst();
    }

    public String getRecordId() {
        return recordId;
    }
}
