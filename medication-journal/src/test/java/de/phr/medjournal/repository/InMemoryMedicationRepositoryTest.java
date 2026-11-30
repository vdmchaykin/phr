package de.phr.medjournal.repository;

import de.phr.medjournal.model.Medication;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


class InMemoryMedicationRepositoryTest {

    @Test
    void emptyList() {
        InMemoryMedicationRepository repository = new InMemoryMedicationRepository();

        assertEquals(new ArrayList<>(), repository.findAll());
    }

    @Test
    void correctOrderOfAdding() {
        Medication med1 = new Medication("Ibuprofen", "400  mg", LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 31));
        Medication med2 = new Medication("Paracetamol", "400  mg", LocalDate.of(2026, 11, 25), LocalDate.of(2026, 12, 25));

        InMemoryMedicationRepository repository = new InMemoryMedicationRepository();

        repository.save(med1);
        repository.save(med2);

        assertEquals(List.of(med1, med2), repository.findAll());
    }

    @Test
    void saveNull() {
        Medication med = null;
        InMemoryMedicationRepository repository = new InMemoryMedicationRepository();

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> repository.save(med));
        assertEquals("Medication must not be null", e.getMessage());
    }

    @Test
    void changeOfTheList() {
        Medication med1 = new Medication("Ibuprofen", "400 mg", LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 31));
        Medication med2 = new Medication("Paracetamol", "400 mg", LocalDate.of(2026, 11, 25), LocalDate.of(2026, 12, 25));

        InMemoryMedicationRepository repository = new InMemoryMedicationRepository();

        repository.save(med1);
        repository.save(med2);

        List<Medication> filledRepository = repository.findAll();

        assertThrows(UnsupportedOperationException.class, () -> filledRepository.add(med1));
        assertEquals(List.of(med1, med2), repository.findAll());
    }
}
