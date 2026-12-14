package lt.fitplan;

import java.util.HashMap;
import java.util.Map;

// Demonstraciniai A/B nustatymai. Laikomi atmintyje tik programos veikimo metu.
public class ClientSettingsStore {
    private final Map<String, ClientSettings> settings = new HashMap<>(Map.of(
            "A", new ClientSettings(true),
            "B", new ClientSettings(false)
    ));

    public ClientSettings get(String clientId) {
        ClientSettings value = settings.get(clientId);
        if (value == null) {
            throw new IllegalArgumentException("Nezinomas klientas");
        }
        return value;
    }

    public void setBendraVpJ(String clientId, boolean useJ) {
        get(clientId); // Neleidziame sukurti nezinomo kliento.
        settings.put(clientId, new ClientSettings(useJ));
    }
}
