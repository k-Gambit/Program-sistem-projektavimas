package lt.fitplan.saas;

import lt.fitplan.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PlanController {
    private final PlanGenerator generator;
    private final PlanRepository repository;
    private final SqliteClientSettingsStore settings;

    public PlanController(PlanGenerator generator, PlanRepository repository, SqliteClientSettingsStore settings) {
        this.generator = generator;
        this.repository = repository;
        this.settings = settings;
    }

    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("status", "veikia");
    }

    @GetMapping("/me")
    public Map<String, String> me(Authentication auth) {
        return Map.of("username", auth.getName(), "clientId", SecurityConfig.clientId(auth),
                "role", auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))
                        ? "ADMIN" : "USER");
    }

    @PostMapping("/plans")
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedPlan generate(@RequestBody PlanRequest request, Authentication auth) {
        String clientId = SecurityConfig.clientId(auth);
        if (request.goal() == null) throw new IllegalArgumentException("Nenurodytas tikslas");
        WorkoutPlan plan = generator.generate(request, settings.get(clientId));
        int id = repository.savePlan(clientId, PlanFormatter.formatPlan(plan));
        return new CreatedPlan(id, clientId, plan);
    }

    @GetMapping("/plans")
    public List<SavedPlan> plans(Authentication auth) {
        String clientId = SecurityConfig.clientId(auth);
        return repository.getClientPlanIds(clientId).stream()
                .map(id -> new SavedPlan(id, clientId, repository.getPlan(clientId, id)))
                .toList();
    }

    @GetMapping("/plans/{id}")
    public SavedPlan plan(@PathVariable int id, Authentication auth) {
        String clientId = SecurityConfig.clientId(auth);
        String plan = repository.getPlan(clientId, id);
        if (plan == null) throw notFound();
        return new SavedPlan(id, clientId, plan);
    }

    @PutMapping("/plans/{id}")
    public SavedPlan update(@PathVariable int id, @RequestBody PlanUpdate update, Authentication auth) {
        String clientId = SecurityConfig.clientId(auth);
        if (update.planText() == null || update.planText().isBlank() || update.planText().length() > 20000)
            throw new IllegalArgumentException("Plano tekstas turi būti 1–20000 simbolių");
        if (!repository.updatePlan(clientId, id, update.planText())) throw notFound();
        return new SavedPlan(id, clientId, update.planText());
    }

    @GetMapping("/settings")
    public ClientSettings settings(Authentication auth) {
        return settings.get(SecurityConfig.clientId(auth));
    }

    @PutMapping("/settings")
    public ClientSettings updateSettings(@RequestBody SettingsUpdate update, Authentication auth) {
        if (update.bendraVpJ() == null) throw new IllegalArgumentException("Nurodykite bendraVpJ: true arba false");
        return settings.setBendraVpJ(SecurityConfig.clientId(auth), update.bendraVpJ());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalidInput(IllegalArgumentException e) {
        return Map.of("error", e.getMessage() == null ? "Netinkama įvestis" : e.getMessage());
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Planas nerastas");
    }

    public record CreatedPlan(int id, String clientId, WorkoutPlan plan) {}
    public record SavedPlan(int id, String clientId, String planText) {}
    public record PlanUpdate(String planText) {}
    public record SettingsUpdate(Boolean bendraVpJ) {}
}
