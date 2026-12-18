package uk.ac.uwl.lhm.component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import uk.ac.uwl.lhm.model.Practitioner;
import uk.ac.uwl.lhm.model.Service;

/** Provided interface of PractitionerManager (A1 Task 5). */
public interface IPractitionerService {

    void addPractitioner(Practitioner practitioner);

    Practitioner allocatePractitioner();

    BigDecimal estimateCost(Practitioner practitioner, List<Service> services);

    Optional<Practitioner> findPractitioner(String practitionerId);
}
