package de.phr.medjournal.repository;

import de.phr.medjournal.model.Medication;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvMedicationRepository implements MedicationRepository {
    private final Path file;
    private final List<Medication> medications = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();

    public CsvMedicationRepository(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("File must not be null");
        }
        this.file = file;
        load();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                return;
            }
            if (!MedicationCsv.HEADER.equals(header)) {
                warnings.add("Unexpected header on line 1: " + header);
            }
            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.isBlank()) {
                    continue;
                }
                try {
                    medications.add(MedicationCsv.fromLine(line));
                } catch (CsvFormatException e) {
                    warnings.add("Skipping line %d: %s".formatted(lineNumber, e.getMessage()));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read medications file: " + file, e);
        }
    }

    @Override
    public void save(Medication entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Medication must not be null");
        }
        List<Medication> tempMedications = new ArrayList<>(medications);
        tempMedications.add(entity);

        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write(MedicationCsv.HEADER);
            writer.newLine();

            for (Medication medication : tempMedications) {
                writer.write(MedicationCsv.toLine(medication));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write medications file: " + file, e);
        }
        medications.add(entity);
    }

    @Override
    public List<Medication> findAll() {
        return List.copyOf(medications);
    }

    public List<String> getWarnings() {
        return List.copyOf(warnings);
    }
}
