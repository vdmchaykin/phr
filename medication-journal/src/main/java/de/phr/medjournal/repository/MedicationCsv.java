package de.phr.medjournal.repository;

import de.phr.medjournal.repository.CsvFormatException;
import de.phr.medjournal.model.Medication;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class MedicationCsv {
    private static final String SEPARATOR = ";";
    private static final int FIELD_COUNT = 4;

    public static final String HEADER = String.join(SEPARATOR, "name", "dosage", "start", "end");

    private MedicationCsv() {
    }

    public static String toLine(Medication m) {
        return String.join(SEPARATOR, m.name(), m.dosage(), m.start().toString(), m.end() != null ? m.end().toString() : "");
    }

    public static Medication fromLine(String line) throws CsvFormatException {
        if (line == null || line.isBlank()) {
            throw new CsvFormatException("Empty line");
        }
        String[] fields = line.split(SEPARATOR, -1);

        if (fields.length != FIELD_COUNT) {
            throw new CsvFormatException("Expected %d fields but got %d".formatted(FIELD_COUNT, fields.length));
        }
        try {
            LocalDate start = LocalDate.parse(fields[2].strip());
            LocalDate end = fields[3].isBlank() ? null : LocalDate.parse(fields[3].strip());
            return new Medication(fields[0], fields[1], start, end);
        } catch (DateTimeParseException e) {
            throw new CsvFormatException("Invalid date: " + e.getParsedString(), e);
        } catch (IllegalArgumentException e) {
            throw new CsvFormatException(e.getMessage(), e);
        }
    }

}
