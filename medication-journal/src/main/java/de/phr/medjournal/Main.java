package de.phr.medjournal;

import de.phr.medjournal.cli.ConsoleApp;
import de.phr.medjournal.model.Medication;
import de.phr.medjournal.repository.InMemoryMedicationRepository;
import de.phr.medjournal.repository.MedicationRepository;
import de.phr.medjournal.service.MedicationService;

import java.io.PrintStream;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Scanner;

public class Main {
     public static void main(String[] args) {
        MedicationRepository repository = new InMemoryMedicationRepository();
        MedicationService service = new MedicationService(repository, Clock.systemDefaultZone());

        ConsoleApp app = new ConsoleApp(service, new Scanner(System.in), new PrintStream(System.out));
        app.run();
    }

}
