package uk.ac.uwl.lhm.component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import uk.ac.uwl.lhm.model.Practitioner;
import uk.ac.uwl.lhm.model.Service;
import uk.ac.uwl.lhm.ocl.Ocl;

/** Allocates the contact practitioner and estimates cost (A1 component PractitionerManager). */
public class PractitionerManager implements IPractitionerService {

    private final List<Practitioner> practitioners = new ArrayList<>();

    @Override
    public void addPractitioner(Practitioner practitioner) {
        practitioners.add(practitioner);
    }

    /**
     * Mirrors the A1 sequence diagram loop: isAvailable() is sent to each
     * practitioner in turn until one answers true.
     *
     * context PractitionerManager::allocatePractitioner() : Practitioner
     * pre  BR05: self.practitioners->exists(p | p.isAvailable())
     * post BR05: self.practitioners->includes(result) and result.isAvailable()
     */
    @Override
    public Practitioner allocatePractitioner() {
        Practitioner chosen = null;
        for (Practitioner p : practitioners) {          // loop [until an available practitioner is found]
            if (p.isAvailable()) {
                chosen = p;
                break;                                   // stop as soon as one is found
            }
        }
        if (chosen == null) {                            // opt [no practitioner available] -> A2
            throw new NoPractitionerAvailableException();
        }
        Ocl.post("BR05", practitioners.contains(chosen) && chosen.isAvailable(),
                "self.practitioners->includes(result) and result.isAvailable()");
        return chosen;
    }

    @Override
    public BigDecimal estimateCost(Practitioner practitioner, List<Service> services) {
        return practitioner.estimateCost(services);
    }

    @Override
    public Optional<Practitioner> findPractitioner(String practitionerId) {
        return practitioners.stream().filter(p -> p.getPersonId().equals(practitionerId)).findFirst();
    }
}
