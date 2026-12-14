package lt;

import lt.fitplan.*;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PlanGeneratorTest {

    private final PlanGenerator generator =
            new PlanGenerator(
                    new ExerciseCatalog(),
                    new WorkoutTemplates()
            );

    @Test
    void normalusAtvejis() {
        PlanRequest request = new PlanRequest(
                "BENDRA",
                "PRADEDANTYSIS",
                List.of(1, 3, 5),
                60
        );

        WorkoutPlan plan = generator.generate(request);

        assertEquals(3, plan.workouts().size());

        assertEquals(
                List.of("U01", "U03", "U05", "U08", "U10", "U12"),
                ids(plan.workouts().get(0))
        );

        assertEquals(
                List.of("L01", "L03", "L06", "L10", "L08", "L12"),
                ids(plan.workouts().get(1))
        );

        assertEquals(
                List.of("U05", "U08", "L06", "L08", "U03", "L01"),
                ids(plan.workouts().get(2))
        );

        for (Workout workout : plan.workouts()) {
            assertEquals(2, workout.sets());
            assertEquals("8–12", workout.repetitions());
        }
    }

    @Test
    void ribinisAtvejis() {
        PlanRequest request = new PlanRequest(
                "JEGA",
                "VIDUTINIS",
                List.of(1, 2, 3, 4, 5),
                20
        );

        WorkoutPlan plan = generator.generate(request);

        assertEquals(5, plan.workouts().size());

        assertEquals(
                List.of("U01", "U03", "U05", "U07"),
                ids(plan.workouts().get(0))
        );

        assertEquals(
                List.of("L01", "L03", "L05", "L09"),
                ids(plan.workouts().get(1))
        );

        assertEquals(
                List.of("U05", "U07", "L05", "L07"),
                ids(plan.workouts().get(2))
        );

        assertEquals(
                List.of("U01", "U03", "U09", "U11"),
                ids(plan.workouts().get(3))
        );

        assertEquals(
                List.of("L01", "L03", "L07", "L11"),
                ids(plan.workouts().get(4))
        );

        for (Workout workout : plan.workouts()) {
            assertEquals(3, workout.sets());
            assertEquals("5–8", workout.repetitions());
        }
    }

    @Test
    void netinkamaIvestis() {
        PlanRequest request = new PlanRequest(
                "BENDRA",
                "PRADEDANTYSIS",
                List.of(),
                60
        );

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> generator.generate(request)
                );

        assertEquals(
                "Pasirinkite 1–5 skirtingas savaitės dienas",
                exception.getMessage()
        );
    }

    @Test
    void moduliarumoTestas() {
        WorkoutTemplates templates = new WorkoutTemplates();
        ExerciseCatalog catalog = new ExerciseCatalog();

        String bendra = templates.getVariant("BENDRA", "VP");
        assertEquals("J", bendra);
        assertEquals("U05", catalog.findExercise("VP", bendra).getId());

        String jega = templates.getVariant("JEGA", "VP");
        assertEquals("J", jega);
        assertEquals("U05", catalog.findExercise("VP", jega).getId());

        String istverme = templates.getVariant("ISTVERME", "VP");
        assertEquals("I", istverme);
        assertEquals("U06", catalog.findExercise("VP", istverme).getId());
    }

    private List<String> ids(Workout workout) {
        return workout.exercises()
                .stream()
                .map(Exercise::getId)
                .toList();
    }
}
