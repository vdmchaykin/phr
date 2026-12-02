package de.phr.medjournal.service;

import de.phr.medjournal.model.Medication;
import de.phr.medjournal.repository.MedicationRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class MedicationService {
    private final MedicationRepository repository;
    private final Clock clock;

    public MedicationService(MedicationRepository repository, Clock clock) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository must not be null");
        }
        this.repository = repository;

        if (clock == null) {
            throw new IllegalArgumentException("Clock must not be null");
        }
        this.clock = clock;
    }

    public void add(Medication m) {
        repository.save(m);
    }

    public List<Medication> listAll() {
        return repository.findAll();
    }

    public List<Medication> listCurrent() {
        List<Medication> medications = repository.findAll();
        LocalDate today = today();
        return medications.stream()
                .filter(medication -> medication.isActiveOn(today))
                .sorted(Comparator.comparing(Medication::name, String.CASE_INSENSITIVE_ORDER))
                .toList();

    }

    public LocalDate today() {
        return LocalDate.now(this.clock);
    }
}


