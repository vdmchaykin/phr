package de.phr.medjournal.repository;

import de.phr.medjournal.model.Medication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvMedicationRepositoryTest {

    @TempDir
    Path dir;

    private Path file() {
        return dir.resolve("medications.csv");
    }

    @Test
    void missingFileGivesEmptyJournalWithoutWarnings() {
        CsvMedicationRepository repository = new CsvMedicationRepository(file());

        assertEquals(List.of(), repository.findAll());
        assertEquals(List.of(), repository.getWarnings());
        assertFalse(Files.exists(file()));
    }

    @Test
    void emptyFileGivesEmptyJournalWithoutWarnings() throws IOException {
        Files.writeString(file(), "");

        CsvMedicationRepository repository = new CsvMedicationRepository(file());

        assertEquals(List.of(), repository.findAll());
        assertEquals(List.of(), repository.getWarnings());
    }

    @Test
    void savedMedicationsAreLoadedByNewInstance() {
        Medication ibuprofen = new Medication("Ibuprofen", "400 mg, 3x daily",
                LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 20));
        Medication vitaminD = Medication.ongoing("Vitamin D", "1000 IE daily", LocalDate.of(2026, 1, 1));

        CsvMedicationRepository writer = new CsvMedicationRepository(file());
        writer.save(ibuprofen);
        writer.save(vitaminD);

        CsvMedicationRepository reader = new CsvMedicationRepository(file());

        assertEquals(List.of(ibuprofen, vitaminD), reader.findAll());
        assertEquals(List.of(), reader.getWarnings());
    }

    @Test
    void writesExpectedCsvFormat() throws IOException {
        CsvMedicationRepository repository = new CsvMedicationRepository(file());
        repository.save(new Medication("Ibuprofen", "400 mg, 3x daily",
                LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 20)));
        repository.save(Medication.ongoing("Vitamin D", "1000 IE daily", LocalDate.of(2026, 1, 1)));

        List<String> lines = Files.readAllLines(file());

        assertEquals(List.of(
                "name;dosage;start;end",
                "Ibuprofen;400 mg, 3x daily;2026-11-10;2026-11-20",
                "Vitamin D;1000 IE daily;2026-01-01;"), lines);
    }

    @Test
    void saveAppendsToAlreadyLoadedMedications() {
        Medication first = Medication.ongoing("Vitamin D", "1000 IE daily", LocalDate.of(2026, 1, 1));
        Medication second = Medication.ongoing("Magnesium", "300 mg", LocalDate.of(2026, 9, 1));
        new CsvMedicationRepository(file()).save(first);

        CsvMedicationRepository afterRestart = new CsvMedicationRepository(file());
        afterRestart.save(second);

        assertEquals(List.of(first, second), new CsvMedicationRepository(file()).findAll());
    }

    @Test
    void brokenLinesAreSkippedWithLineNumbers() throws IOException {
        Files.writeString(file(), """
                name;dosage;start;end
                Ibuprofen;400 mg;2026-11-10;2026-11-20
                Aspirin;100 mg
                Paracetamol;500 mg;2026-13-01;

                Vitamin D;1000 IE daily;2026-01-01;
                ;10 mg;2026-02-01;
                Zinc;15 mg;2026-05-10;2026-05-01
                """);

        CsvMedicationRepository repository = new CsvMedicationRepository(file());

        List<String> names = repository.findAll().stream().map(Medication::name).toList();
        assertEquals(List.of("Ibuprofen", "Vitamin D"), names);

        List<String> warnings = repository.getWarnings();
        assertEquals(4, warnings.size());
        assertTrue(warnings.get(0).startsWith("Skipping line 3:"), warnings.get(0));
        assertTrue(warnings.get(1).startsWith("Skipping line 4:"), warnings.get(1));
        assertTrue(warnings.get(2).startsWith("Skipping line 7:"), warnings.get(2));
        assertTrue(warnings.get(3).startsWith("Skipping line 8:"), warnings.get(3));
    }

    @Test
    void unexpectedHeaderGivesWarningButDataIsLoaded() throws IOException {
        Files.writeString(file(), """
                medication;dose;from;to
                Vitamin D;1000 IE daily;2026-01-01;
                """);

        CsvMedicationRepository repository = new CsvMedicationRepository(file());

        assertEquals(List.of(Medication.ongoing("Vitamin D", "1000 IE daily", LocalDate.of(2026, 1, 1))),
                repository.findAll());
        assertEquals(List.of("Unexpected header on line 1: medication;dose;from;to"), repository.getWarnings());
    }

    @Test
    void failedSaveKeepsMemoryUnchanged() {
        Path inMissingFolder = dir.resolve("missing-folder").resolve("medications.csv");
        CsvMedicationRepository repository = new CsvMedicationRepository(inMissingFolder);

        UncheckedIOException e = assertThrows(UncheckedIOException.class, () ->
                repository.save(Medication.ongoing("Vitamin D", "1000 IE daily", LocalDate.of(2026, 1, 1))));

        assertTrue(e.getMessage().startsWith("Cannot write medications file:"), e.getMessage());
        assertEquals(List.of(), repository.findAll());
    }

    @Test
    void unreadableFileFailsFast() throws IOException {
        Files.createDirectory(file());

        UncheckedIOException e = assertThrows(UncheckedIOException.class, () ->
                new CsvMedicationRepository(file()));

        assertTrue(e.getMessage().startsWith("Cannot read medications file:"), e.getMessage());
    }

    @Test
    void saveNull() {
        CsvMedicationRepository repository = new CsvMedicationRepository(file());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> repository.save(null));

        assertEquals("Medication must not be null", e.getMessage());
    }

    @Test
    void nullPathIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
                new CsvMedicationRepository(null));

        assertEquals("File must not be null", e.getMessage());
    }
}
