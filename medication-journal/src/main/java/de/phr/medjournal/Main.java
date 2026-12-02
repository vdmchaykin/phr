package de.phr.medjournal;

import de.phr.medjournal.cli.ConsoleApp;
import de.phr.medjournal.repository.CsvMedicationRepository;
import de.phr.medjournal.service.MedicationService;

import java.nio.file.Path;
import java.time.Clock;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        CsvMedicationRepository repository = new CsvMedicationRepository(Path.of("medications.csv"));
        MedicationService service = new MedicationService(repository, Clock.systemDefaultZone());

        ConsoleApp app = new ConsoleApp(service, new Scanner(System.in), System.out);
        repository.getWarnings().forEach(System.out::println);

        app.run();
    }

}
