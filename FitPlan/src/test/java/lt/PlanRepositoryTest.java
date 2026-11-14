package lt;

import lt.fitplan.PlanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PlanRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void klientuDuomenuAtskyrimas() {
        // Kiekvienam testui sukuriama atskira duomenu baze
        Path dbPath = tempDir.resolve("test.db");

        PlanRepository repository =
                new PlanRepository(dbPath.toString());

        // Klientas A issaugo savo plana
        int planId = repository.savePlan(
                "A",
                "Kliento A treniruociu planas"
        );

        // Klientas A gali perskaityti savo plana
        assertEquals(
                "Kliento A treniruociu planas",
                repository.getPlan("A", planId)
        );

        // Klientas B negali perskaityti A plano
        assertNull(repository.getPlan("B", planId));

        // Klientas B negali pakeisti A plano
        assertFalse(
                repository.updatePlan(
                        "B",
                        planId,
                        "Pakeistas planas"
                )
        );

        // Kliento A planas liko nepakites
        assertEquals(
                "Kliento A treniruociu planas",
                repository.getPlan("A", planId)
        );

        // B klientas nemato A plano savo sarase
        assertEquals(
                List.of(),
                repository.getClientPlanIds("B")
        );

        assertEquals(
                List.of(planId),
                repository.getClientPlanIds("A")
        );
    }
}
