package lt;

import lt.fitplan.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ClientSettingsTest {
    private final PlanGenerator generator = new PlanGenerator(
            new ExerciseCatalog(), new WorkoutTemplates());

    private PlanRequest request() {
        return new PlanRequest("BENDRA", "PRADEDANTYSIS", List.of(1, 3, 5), 60);
    }

    private String firstVpId(String clientId, ClientSettingsStore store) {
        return generator.generate(request(), store.get(clientId))
                .workouts().get(0).exercises().get(2).getId();
    }

    @Test
    void duKlientaiNaudojaSkirtingusNustatymus() {
        ClientSettingsStore store = new ClientSettingsStore();
        assertEquals("U05", firstVpId("A", store));
        assertEquals("U06", firstVpId("B", store));
    }

    @Test
    void pakeitusTikAKlientaBNesikeicia() {
        ClientSettingsStore store = new ClientSettingsStore();
        store.setBendraVpJ("A", false);
        assertEquals("U06", firstVpId("A", store));
        assertEquals("U06", firstVpId("B", store));

        store.setBendraVpJ("A", true);
        assertEquals("U05", firstVpId("A", store));
        assertEquals("U06", firstVpId("B", store));
    }

    @Test
    void kitiTikslaiNepriklausoNuoKlientoNustatymo() {
        ClientSettingsStore store = new ClientSettingsStore();
        WorkoutTemplates templates = new WorkoutTemplates();
        assertEquals("J", templates.getVariant("JEGA", "VP", store.get("B")));
        assertEquals("I", templates.getVariant("ISTVERME", "VP", store.get("A")));
    }
}
