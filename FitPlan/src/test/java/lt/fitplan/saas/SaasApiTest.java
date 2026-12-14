package lt.fitplan.saas;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;
import java.nio.file.Files;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Base64;
import lt.fitplan.PlanRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = SaasApplication.class)
@AutoConfigureMockMvc
class SaasApiTest {
    static final Path tempDir = tempDirectory();

    private static Path tempDirectory() {
        try {
            return Files.createTempDirectory("fitplan-api-test-");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @AfterAll
    static void cleanup() throws IOException {
        Files.deleteIfExists(tempDir.resolve("saas.db"));
        Files.deleteIfExists(tempDir);
    }
    @Autowired MockMvc api;
    @Autowired ObjectMapper json;
    @Autowired SqliteClientSettingsStore settings;

    static final String REQUEST = """
            {"goal":"BENDRA","level":"PRADEDANTYSIS","days":[1,3,5],"duration":60}
            """;
    static final String PASSWORD = "TestOnly123!";

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("fitplan.db-path", () -> tempDir.resolve("saas.db").toString());
        for (String user : new String[]{"a-admin", "a-user", "b-admin", "b-user"})
            registry.add("fitplan.password." + user, () -> PASSWORD);
    }

    @BeforeEach
    void resetSettings() {
        settings.setBendraVpJ("A", true);
        settings.setBendraVpJ("B", false);
    }

    private String basic(String user) {
        return "Basic " + Base64.getEncoder().encodeToString((user + ":" + PASSWORD)
                .getBytes(StandardCharsets.UTF_8));
    }

    private int create(String user, String expectedVp) throws Exception {
        String body = api.perform(post("/api/plans")
                        .header("Authorization", basic(user))
                        .contentType("application/json").content(REQUEST))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plan.workouts[0].exercises[2].id").value(expectedVp))
                .andExpect(header().doesNotExist("Set-Cookie"))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("id").asInt();
    }

    @Test
    void loginRequiredAndNoSession() throws Exception {
        api.perform(get("/api/ping")).andExpect(status().isOk());
        api.perform(get("/api/me")).andExpect(status().isUnauthorized());
        api.perform(get("/api/me").header("Authorization", "Basic dXNlckE6d3Jvbmc="))
                .andExpect(status().isUnauthorized());
        api.perform(get("/api/me").header("Authorization", basic("userA")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.clientId").value("A"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(header().doesNotExist("Set-Cookie"));
        api.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void otherTenantCannotReadOrChangePlan() throws Exception {
        int id = create("userA", "U05");
        api.perform(get("/api/plans/" + id).header("Authorization", basic("adminB")))
                .andExpect(status().isNotFound());
        api.perform(put("/api/plans/" + id).header("Authorization", basic("adminB"))
                        .contentType("application/json").content("{\"planText\":\"Netinkamas pakeitimas\"}"))
                .andExpect(status().isNotFound());
        api.perform(get("/api/plans").header("Authorization", basic("userB")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isEmpty());
        api.perform(get("/api/plans/" + id).header("Authorization", basic("adminA")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.clientId").value("A"))
                .andExpect(jsonPath("$.planText").value(org.hamcrest.Matchers.containsString("U05")));
        api.perform(put("/api/plans/" + id).header("Authorization", basic("userA"))
                        .contentType("application/json").content("{\"planText\":\"Atnaujintas planas\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.planText").value("Atnaujintas planas"));
        assertEquals("Atnaujintas planas", new PlanRepository(tempDir.resolve("saas.db").toString()).getPlan("A", id));
    }

    @Test
    void onlyAdminChangesOwnSettingsAndPlans() throws Exception {
        create("userA", "U05");
        create("userB", "U06");
        api.perform(put("/api/settings").header("Authorization", basic("userA"))
                        .contentType("application/json").content("{\"bendraVpJ\":false}"))
                .andExpect(status().isForbidden());
        assertTrue(settings.get("A").bendraVpJ());
        api.perform(put("/api/settings").header("Authorization", basic("adminA"))
                        .contentType("application/json").content("{\"bendraVpJ\":false}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.bendraVpJ").value(false));
        create("userA", "U06");
        create("userB", "U06");
        // Naujas saugyklos objektas nuskaito DB, o ne ankstesnio objekto atmintį.
        SqliteClientSettingsStore reopened = new SqliteClientSettingsStore(tempDir.resolve("saas.db").toString());
        assertFalse(reopened.get("A").bendraVpJ());
        assertFalse(reopened.get("B").bendraVpJ());
        api.perform(put("/api/settings").header("Authorization", basic("adminB"))
                        .contentType("application/json").content("{\"bendraVpJ\":true}"))
                .andExpect(status().isOk());
        create("userA", "U06");
        create("userB", "U05");
    }

    @Test
    void clientIdCannotBeSuppliedInBody() throws Exception {
        api.perform(post("/api/plans").header("Authorization", basic("userA"))
                        .contentType("application/json").content("""
                                {"clientId":"B","goal":"BENDRA","level":"PRADEDANTYSIS","days":[1,3,5],"duration":60}
                                """))
                .andExpect(status().isBadRequest());
        api.perform(put("/api/settings").header("Authorization", basic("adminA"))
                        .contentType("application/json").content("{\"clientId\":\"B\",\"bendraVpJ\":true}"))
                .andExpect(status().isBadRequest());
        assertFalse(settings.get("B").bendraVpJ());
    }

    @Test
    void invalidInputRejected() throws Exception {
        api.perform(post("/api/plans").header("Authorization", basic("userA"))
                        .contentType("application/json").content("{\"goal\":\"BENDRA\",\"level\":\"PRADEDANTYSIS\",\"days\":[],\"duration\":60}"))
                .andExpect(status().isBadRequest());
        api.perform(put("/api/settings").header("Authorization", basic("adminA"))
                        .contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        assertTrue(settings.get("A").bendraVpJ());
    }
}
