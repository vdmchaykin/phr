package de.phr.medjournal.cli;

import de.phr.medjournal.model.Medication;
import de.phr.medjournal.service.MedicationService;

import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private final MedicationService service;
    private final Scanner in;
    private final PrintStream out;

    public ConsoleApp(MedicationService service, Scanner input, PrintStream output) {
        if (service == null) {
            throw new IllegalArgumentException("Service must not be null");
        }
        if (input == null) {
            throw new IllegalArgumentException("Input must not be null");
        }
        if (output == null) {
            throw new IllegalArgumentException("Output must not be null");
        }
        this.service = service;
        this.in = input;
        this.out = output;
    }

    public void run() {
        boolean running = true;
        this.out.println("=== Medication journal ===");

        while (running) {
            printMenu();
            if (!in.hasNextLine()) {
                break;
            }

            String command = in.nextLine().strip();

            switch (command) {
                case "1" -> addMedication();
                case "2" -> listAll();
                case "3" -> listCurrent();
                case "0" -> running = false;
                default -> this.out.println("Unknown option: " + command);
            }
        }
        this.out.println("Bye!");
    }

    private void printMenu() {
        String menu = """
                (1) Add medication
                (2) List all
                (3) List current
                (0) Exit
                """;
        this.out.print(menu);
        this.out.print("> ");
    }

    private void addMedication() {
        String name = readLine("Medication name: ");
        String dosage = readLine("Dosage: ");
        String startLine = readLine("Start (YYYY-MM-DD): ");
        String endLine = readLine("End (YYYY-MM-DD): ");

        try {
            LocalDate start = LocalDate.parse(startLine);
            LocalDate end = endLine.isBlank() ? null : LocalDate.parse(endLine);
            Medication medication = new Medication(name, dosage, start, end);
            this.service.add(medication);
            this.out.println("Medication was saved");
        } catch (DateTimeParseException e) {
            this.out.println("Invalid date, expected YYYY-MM-DD");
        } catch (IllegalArgumentException e) {
            this.out.println("Error: " + e.getMessage());
        } catch (UncheckedIOException e) {
            this.out.println("Could not save medication: " + e.getMessage());
        }

    }

    private void listAll() {
        List<Medication> list = this.service.listAll();
        if (list.isEmpty()) {
            this.out.println("No medications yet.");
            return;
        }

        printFormatedMedications(list);
    }

    private void listCurrent() {
        this.out.println("Current medications on " + this.service.today() + ":");
        List<Medication> list = this.service.listCurrent();
        if (list.isEmpty()) {
            this.out.println("No current medications.");
            return;
        }

        printFormatedMedications(list);
    }

    private String formatMedicationOutput(Medication medication) {
        return "%s | %s | %s - %s".formatted(medication.name(), medication.dosage(),
                medication.start(), medication.isOngoing() ? "ongoing" : medication.end());
    }

    private void printFormatedMedications(List<Medication> list) {
        for (Medication medication : list) {
            this.out.println(formatMedicationOutput(medication));
        }
    }

    private String readLine(String prompt) {
        this.out.print(prompt);
        return this.in.hasNextLine() ? this.in.nextLine().strip() : "";
    }

}
