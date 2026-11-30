package de.phr.medjournal.repository;

import de.phr.medjournal.model.Medication;

import java.util.List;
import java.util.Optional;

public interface MedicationRepository {
    void save(Medication entity);

    List<Medication> findAll();
}
