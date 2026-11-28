package sysc4806.project.FeatureToggling;

import org.ff4j.FF4j;
import org.ff4j.audit.repository.InMemoryEventRepository;
import org.ff4j.property.store.InMemoryPropertyStore;
import org.ff4j.store.InMemoryFeatureStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan("org.ff4j.aop")
public class FF4jConfig {

    // Enable via environment variables for azure deployment
    // Will probably remove front end toggle later
    @Value("${TOGGLE_MULTIPLE_CHOICE:false}") private boolean multipleChoice;
    @Value("${TOGGLE_NUMBER_RANGE:false}")    private boolean numberRange;
    @Value("${TOGGLE_TEXT:false}")            private boolean text;
    @Value("${TOGGLE_BARCHART:false}")        private boolean mcBarChart;

    @Bean
    public FF4j getFF4j() {
        FF4j ff4j = new FF4j();

        ff4j.setFeatureStore(new InMemoryFeatureStore());
        ff4j.setPropertiesStore(new InMemoryPropertyStore());
        ff4j.setEventRepository(new InMemoryEventRepository());

        ff4j.audit(true);
        ff4j.autoCreate(true);

        ff4j.createFeature("multipleChoice", multipleChoice );
        ff4j.createFeature("numberRange", numberRange);
        ff4j.createFeature("text", text);
        ff4j.createFeature("multipleChoiceChart", mcBarChart);
        return ff4j;
    }
}
