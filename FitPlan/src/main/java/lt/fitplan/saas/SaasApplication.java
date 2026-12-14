package lt.fitplan.saas;

import lt.fitplan.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SaasApplication {
    public static void main(String[] args) {
        SpringApplication.run(SaasApplication.class, args);
    }

    @Bean
    PlanGenerator planGenerator() {
        return new PlanGenerator(new ExerciseCatalog(), new WorkoutTemplates());
    }

    @Bean
    PlanRepository planRepository(@Value("${fitplan.db-path}") String path) {
        return new PlanRepository(path);
    }

    @Bean
    SqliteClientSettingsStore clientSettings(@Value("${fitplan.db-path}") String path) {
        return new SqliteClientSettingsStore(path);
    }
}
