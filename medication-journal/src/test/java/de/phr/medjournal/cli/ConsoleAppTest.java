package de.phr.medjournal.cli;

import de.phr.medjournal.model.Medication;
import de.phr.medjournal.repository.InMemoryMedicationRepository;
import de.phr.medjournal.service.MedicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class ConsoleAppTest {
    private MedicationService service;
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-16T12:00:00Z") , ZoneOffset.UTC);
    private LocalDate TODAY = LocalDate.now(CLOCK);

    @BeforeEach
    void setUp() {
        service = new MedicationService(new InMemoryMedicationRepository(), CLOCK);
    }

    private String run(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);

        ConsoleApp app = new ConsoleApp(service, new Scanner(input), out);
        app.run();

        return buffer.toString(StandardCharsets.UTF_8);
    }


    @Test
    void listAllShowsExistingMedication() {
        Medication med = new Medication("Ibuprofen", "400 mg", LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 11, 30));

        service.add(med);
        assertTrue(run("2\n0\n").contains("Ibuprofen"));
    }

    @Test
    void containsOngoingWithoutEnd() {
        String output = run("1\nIbuprofen\n400 mg\n2026-10-31\n\n2\n0\n");

        assertTrue(output.contains("Ibuprofen | 400 mg | 2026-10-31 - ongoing"));

        List<Medication> saved = service.listAll();
        assertEquals(1, saved.size());
        assertTrue(saved.getFirst().isOngoing());
    }

    @Test
    void incorrectDateLeadsToEmptyList() {
        String output = run("1\nIbuprofen\n400 mg\n2026-11-31\n\n2\n0\n");
        assertTrue(output.contains("Invalid date"));

        List<Medication> saved = service.listAll();
        assertEquals(0, saved.size());
    }

    @Test
    void endIsBeforeStart() {
        String output = run("1\nIbuprofen\n400 mg\n2026-11-30\n2026-10-29\n\n2\n0\n");
        assertTrue(output.contains("Error:"));

        List<Medication> saved = service.listAll();
        assertEquals(0, saved.size());
    }

    @Test
    void unknownOption() {
        String output = run("1\nIbuprofen\n400 mg\n2026-11-30\n2026-12-29\n\n99\n0\n");
        assertTrue(output.contains("Unknown option: 99"));
    }

    @Test
    void emptyInput() {
        String output = run("");
        assertTrue(output.contains("Bye!"));
    }

    @Test
    void listCurrentShowsHeaderWithDateAndOnlyCurrentMedications() {
        service.add(new Medication("Ibuprofen", "400 mg", TODAY.minusDays(10), TODAY));
        service.add(new Medication("Paracetamol", "500 mg", TODAY.minusDays(10), TODAY.minusDays(1)));

        String output = run("3\n0\n");

        assertTrue(output.contains("Current medications on 2026-11-16:"));
        assertTrue(output.contains("Ibuprofen"));
        assertFalse(output.contains("Paracetamol"));
    }

    @Test
    void listCurrentOnEmptyJournalShowsMessage() {
        String output = run("3\n0\n");

        assertTrue(output.contains("No current medications."));
    }
}
