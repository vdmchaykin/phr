package de.phr.medjournal.repository;

import de.phr.medjournal.model.Medication;

import java.util.ArrayList;
import java.util.List;

public class InMemoryMedicationRepository implements MedicationRepository {
    private final ArrayList<Medication> repository = new ArrayList<>();

    @Override
    public void save(Medication entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Medication must not be null");
        }

        this.repository.add(entity);
    }

    @Override
    public List<Medication> findAll() {
        return List.copyOf(repository);
    }
}
