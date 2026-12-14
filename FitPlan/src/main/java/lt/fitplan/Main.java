
package lt.fitplan;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final PlanGenerator generator =
            new PlanGenerator(
                    new ExerciseCatalog(),
                    new WorkoutTemplates()
            );

    private static final ClientSettingsStore settingsStore = new ClientSettingsStore();

    private static final PlanRepository repository =
            new PlanRepository("fitplan.db");

    public static void main(String[] args) {

        System.out.println("=== FITPLAN ===");

        while (true) {
            System.out.println("\nPasirinkite klienta:");
            System.out.println("1 - Klientas A");
            System.out.println("2 - Klientas B");
            System.out.println("0 - Baigti programa");

            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("Programa baigta.");
                break;
            }

            String clientId;

            if (choice.equals("1")) {
                clientId = "A";
            } else if (choice.equals("2")) {
                clientId = "B";
            } else {
                System.out.println("Netinkamas pasirinkimas.");
                continue;
            }

            clientMenu(clientId);
        }
    }

    private static void clientMenu(String clientId) {

        while (true) {
            System.out.println("\n=== KLIENTAS " + clientId + " ===");
            System.out.println("1 - Generuoti ir issaugoti plana");
            System.out.println("2 - Mano issaugoti planai");
            System.out.println("3 - Atidaryti plana pagal ID");
            System.out.println("4 - Pakeisti plano teksta pagal ID");
            System.out.println("5 - Keisti BENDRA + VP pratimo varianta (J/I)");
            System.out.println("0 - Grizti i klientu pasirinkima");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> generateAndSave(clientId);
                    case "2" -> showMyPlans(clientId);
                    case "3" -> openPlan(clientId);
                    case "4" -> updatePlan(clientId);
                    case "5" -> changeClientSetting(clientId);
                    case "0" -> {
                        return;
                    }
                    default ->
                            System.out.println("Netinkamas pasirinkimas.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Klaida: iveskite skaiciu.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Klaida: " + e.getMessage());
            }
        }
    }

    private static void generateAndSave(String clientId) {

        System.out.println("\nPasirinkite tiksla:");
        System.out.println("1 - Jega");
        System.out.println("2 - Istverme");
        System.out.println("3 - Bendra fizine forma");

        String goal = switch (readNumber()) {
            case 1 -> "JEGA";
            case 2 -> "ISTVERME";
            case 3 -> "BENDRA";
            default ->
                    throw new IllegalArgumentException("Netinkamas tikslas");
        };

        System.out.println("\nPasirinkite lygi:");
        System.out.println("1 - Pradedantysis");
        System.out.println("2 - Vidutinis");

        String level = switch (readNumber()) {
            case 1 -> "PRADEDANTYSIS";
            case 2 -> "VIDUTINIS";
            default ->
                    throw new IllegalArgumentException("Netinkamas lygis");
        };

        System.out.println("\nIveskite treniruociu dienas (1-7):");
        System.out.println("1=Pirmadienis, ..., 7=Sekmadienis");
        System.out.println("Pavyzdys: 1,3,5");

        String[] parts = scanner.nextLine().split(",", -1);
        List<Integer> days = new ArrayList<>();

        for (String part : parts) {
            days.add(Integer.parseInt(part.trim()));
        }

        System.out.println("\nTreniruotes trukme (20-60 min.):");
        int duration = readNumber();

        PlanRequest request = new PlanRequest(
                goal, level, days, duration
        );

        WorkoutPlan plan = generator.generate(request, settingsStore.get(clientId));

        String planText = formatPlan(plan);

        System.out.println("\n=== SUGENERUOTAS PLANAS ===");
        System.out.println(planText);

        int planId = repository.savePlan(clientId, planText);

        System.out.println("Planas issaugotas!");
        System.out.println("Plano ID: " + planId);
        System.out.println("Klientas: " + clientId);
    }

    private static void changeClientSetting(String clientId) {
        ClientSettings before = settingsStore.get(clientId);
        System.out.println("Dabartinis klientas " + clientId + ": BENDRA + VP = "
                + (before.bendraVpJ() ? "J (U05)" : "I (U06)"));
        System.out.println("Iveskite 1 - J (U05), 2 - I (U06):");
        int choice = readNumber();
        if (choice != 1 && choice != 2) {
            throw new IllegalArgumentException("Pasirinkite 1 arba 2");
        }
        settingsStore.setBendraVpJ(clientId, choice == 1);
        System.out.println("Pakeistas tik kliento " + clientId + " nustatymas.");
    }

    private static void showMyPlans(String clientId) {

        List<Integer> ids =
                repository.getClientPlanIds(clientId);

        System.out.println("\n=== KLIENTO " + clientId + " PLANAI ===");

        if (ids.isEmpty()) {
            System.out.println("Issaugotu planu nera.");
            return;
        }

        for (int id : ids) {
            System.out.println("Planas ID: " + id);
        }
    }

    private static void openPlan(String clientId) {

        System.out.println("Iveskite plano ID:");
        int planId = readNumber();

        String plan = repository.getPlan(clientId, planId);

        if (plan == null) {
            System.out.println("Nerasta.");
        } else {
            System.out.println("\n=== PLANAS " + planId + " ===");
            System.out.println(plan);
        }
    }

    private static void updatePlan(String clientId) {

        System.out.println("Iveskite plano ID:");
        int planId = readNumber();

        // Demonstracinis pakeitimas klientu izoliavimui tikrinti
        boolean updated = repository.updatePlan(
                clientId,
                planId,
                "Atnaujintas demonstracinis planas"
        );

        if (updated) {
            System.out.println("Planas pakeistas.");
        } else {
            System.out.println("Nerasta.");
        }
    }

    private static int readNumber() {
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private static String formatPlan(WorkoutPlan plan) {

        StringBuilder result = new StringBuilder();

        for (Workout workout : plan.workouts()) {

            result.append("Diena: ")
                    .append(workout.day())
                    .append(" | Tipas: ")
                    .append(workout.type())
                    .append("\n");

            for (Exercise exercise : workout.exercises()) {

                result.append("  ")
                        .append(exercise.getId())
                        .append(" - ")
                        .append(exercise.getName())
                        .append(" | ")
                        .append(workout.sets())
                        .append(" serijos x ")
                        .append(workout.repetitions())
                        .append("\n");
            }

            result.append("\n");
        }

        return result.toString();
    }
}
