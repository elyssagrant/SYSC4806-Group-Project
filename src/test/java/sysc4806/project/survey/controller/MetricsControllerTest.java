package sysc4806.project.survey.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import sysc4806.project.survey.SurveyRepository;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static sysc4806.project.survey.controller.SurveyCreationControllerTest.createSurvey;

@SpringBootTest
@AutoConfigureRestTestClient
public class MetricsControllerTest {

    @Autowired
    private RestTestClient restTestClient;

    @MockitoBean
    private SurveyRepository repo;


    @Test
    void testMetrics() {
        when(repo.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(repo.findById(any())).thenReturn(Optional.of(createSurvey()));

        restTestClient.get().uri("/survey/1/metrics")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(List.class);
    }

}
