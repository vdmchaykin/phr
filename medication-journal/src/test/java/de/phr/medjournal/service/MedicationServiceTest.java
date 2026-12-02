package de.phr.medjournal.service;

import de.phr.medjournal.model.Medication;
import de.phr.medjournal.repository.InMemoryMedicationRepository;
import de.phr.medjournal.repository.MedicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleBiFunction;

import static org.junit.jupiter.api.Assertions.*;

class MedicationServiceTest {

    private MedicationService service;
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-16T12:00:00Z") , ZoneOffset.UTC);
    private LocalDate TODAY = LocalDate.now(CLOCK);

    @BeforeEach
    void setUp() {
        MedicationRepository repository = new InMemoryMedicationRepository();
        service = new MedicationService(repository, CLOCK);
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
                new MedicationService(repository, CLOCK));

        assertEquals("Repository must not be null", e.getMessage());
    }

    @Test
    void listCurrentLeavesCorrectMedications() {
        Medication med1 = new Medication("Ibuprofen", "400 mg", LocalDate.of(2026, 9, 30), TODAY);
        Medication med2 = Medication.ongoing("Paracetamol", "400 mg", LocalDate.of(2026, 10, 25));
        Medication med3 = new Medication("Ibuclin", "400 mg", LocalDate.of(2026, 9, 30), TODAY.minusDays(1));
        Medication med4 = new Medication("Pentalgin", "400 mg", TODAY.plusDays(1), LocalDate.of(2026, 12, 25));
        Medication med5 = new Medication("Medikinet", "100 mg", TODAY, LocalDate.of(2026, 12, 25));

        service.add(med1);
        service.add(med3);
        service.add(med2);
        service.add(med4);
        service.add(med5);

        assertEquals(List.of(med1, med5, med2), service.listCurrent());
    }

    @Test
    void listCurrentReturnsEmptyListWIthZeroCurrentMedications() {
        Medication med1 = new Medication("Ibuprofen", "400 mg", LocalDate.of(2026, 9, 30), TODAY.minusDays(1));
        Medication med2 = Medication.ongoing("Paracetamol", "400 mg",TODAY.plusDays(1));

        service.add(med1);
        service.add(med2);

        assertEquals(new ArrayList<>(), service.listCurrent());
    }

    @Test
    void listCurrentSortsByNameIgnoringCase() {
        Medication lowerCase = Medication.ongoing("aspirin", "100 mg", TODAY.minusDays(10));
        Medication upperCase = Medication.ongoing("Zinc", "15 mg", TODAY.minusDays(10));
        Medication mixedCase = Medication.ongoing("magnesium", "300 mg", TODAY.minusDays(10));

        service.add(upperCase);
        service.add(mixedCase);
        service.add(lowerCase);

        assertEquals(List.of(lowerCase, mixedCase, upperCase), service.listCurrent());
    }
}