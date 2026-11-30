package de.phr.medjournal.service;

import de.phr.medjournal.model.Medication;
import de.phr.medjournal.repository.MedicationRepository;

import java.util.List;

public class MedicationService {
    private final MedicationRepository repository;

    public MedicationService(MedicationRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository must not be null");
        }
        this.repository = repository;
    }

    public void add(Medication m) {
        repository.save(m);
    }

    public List<Medication> listAll() {
        return repository.findAll();
    }
}


