package de.phr.medjournal.service;

import de.phr.medjournal.model.Medication;
import de.phr.medjournal.repository.InMemoryMedicationRepository;
import de.phr.medjournal.repository.MedicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MedicationServiceTest {

    private MedicationService service;

    @BeforeEach
    void setUp() {
        MedicationRepository repository = new InMemoryMedicationRepository();
        service = new MedicationService(repository);
    }

    @Test
    void emptyNewService() {
        assertEquals(new ArrayList<>(), service.listAll());
    }

    @Test
    void addTwoMedications() {
        Medication med1 = new Medication("Ibuprofen", "400 mg", LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 31));
        Medication med2 = new Medication("Paracetamol", "400 mg", LocalDate.of(2026, 11, 25), LocalDate.of(2026, 12, 25));

        service.add(med1);
        service.add(med2);

        assertEquals(List.of(med1, med2), service.listAll());
    }

    @Test
    void addNull() {
        Medication med = null;

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
                service.add(med));

        assertEquals("Medication must not be null", e.getMessage());
    }

    @Test
    void medicationServiceNullInitialization() {
        InMemoryMedicationRepository repository = null;
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
                new MedicationService(repository));

        assertEquals("Repository must not be null", e.getMessage());
    }
}