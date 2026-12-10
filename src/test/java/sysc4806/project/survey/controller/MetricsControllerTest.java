package sysc4806.project.survey.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import sysc4806.project.accounts.Account;
import sysc4806.project.accounts.AccountRepository;
import sysc4806.project.survey.Survey;
import sysc4806.project.survey.SurveyRepository;
import sysc4806.project.survey.questions.MultipleChoiceQuestion;
import sysc4806.project.survey.questions.NumberRangeQuestion;
import sysc4806.project.survey.questions.TextQuestion;
import sysc4806.project.survey.responses.MultipleChoiceResponse;
import sysc4806.project.survey.responses.NumberRangeResponse;
import sysc4806.project.survey.responses.TextResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureRestTestClient
@AutoConfigureMockMvc
@WithUserDetails(value = "testuser", setupBefore = TestExecutionEvent.TEST_EXECUTION)
public class MetricsControllerTest {

    @Autowired
    private RestTestClient restTestClient;

    @MockitoBean
    private SurveyRepository repo;

    @MockitoBean
    private AccountRepository accountRepo;

    private final String testUsername = "testuser";
    private final String testPassword = "{id}testpassword";

    @BeforeEach
    void setup() {
        Account account = new Account();
        account.setId(1);
        account.setUsername(testUsername);
        account.setPassword(testPassword);
        account.addToOwnedSurveys(createSurveyWithResponse());

        when(accountRepo.findByUsername(testUsername)).thenReturn(Optional.of(account));
        when(accountRepo.findById(1)).thenReturn(Optional.of(account));
        when(repo.findById(any())).thenReturn(Optional.of(createSurveyWithResponse()));
    }


    @Test
    void testMetrics() {
        when(repo.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(repo.findById(any())).thenReturn(Optional.of(createSurveyWithResponse()));

        restTestClient.get().uri("/survey/1/metrics")
                .headers(h -> h.setBasicAuth(testUsername, testPassword))
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(List.class);
    }

    @Test
    void testNumberOfResults() {
        when(repo.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(repo.findById(any())).thenReturn(Optional.of(createSurveyWithResponse()));

        restTestClient.get()
                .uri("/survey/1/metrics")
                .headers(h -> h.setBasicAuth(testUsername, testPassword))
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(List.class)
                .value(results -> {
                    // Check that there is a result object for each question
                    assertEquals(3, results.size());
                });
    }

    @Test
    void testTextResponses() {
        when(repo.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(repo.findById(any())).thenReturn(Optional.of(createSurveyWithResponse()));

        restTestClient.get()
                .uri("/survey/1/metrics")
                .headers(h -> h.setBasicAuth(testUsername, testPassword))
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(List.class)
                .value((body -> {
                    List<?> results = body;

                    Map<?, ?> result = (Map<?, ?>) results.get(0);
                    Object questionText = result.get("questionText");
                    List<?> textResponses = (List<?>) result.get("textResponses");

                    assertEquals("What is the name of your Capstone?", questionText);
                    assertEquals("Controlled-Variable Tourniquet", textResponses.get(0));
                }));
    }

    @Test
    void testNumberRangeResponses() {
        when(repo.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(repo.findById(any())).thenReturn(Optional.of(createSurveyWithResponse()));

        restTestClient.get()
                .uri("/survey/1/metrics")
                .headers(h -> h.setBasicAuth(testUsername, testPassword))
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(List.class)
                .value((body -> {
                    List<?> results = body;

                    Map<?, ?> result = (Map<?, ?>) results.get(1);
                    Object questionText = result.get("questionText");
                    Object chartResponse = result.get("chart");

                    assertEquals("How many group members do you have?", questionText);
                    assertNotNull(chartResponse);
                }));
    }

    @Test
    void testMultipleChoiceResponses() {
        when(repo.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(repo.findById(any())).thenReturn(Optional.of(createSurveyWithResponse()));

        restTestClient.get()
                .uri("/survey/1/metrics")
                .headers(h -> h.setBasicAuth(testUsername, testPassword))
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(List.class)
                .value((body -> {
                    List<?> results = body;

                    Map<?, ?> result = (Map<?, ?>) results.get(2);
                    Object questionText = result.get("questionText");
                    Object chartResponse = result.get("chart");

                    assertEquals("What department are you working under?", questionText);
                    assertNotNull(chartResponse);
                }));
    }

    private static Survey createSurveyWithResponse() {
        // Create a new Survey
        Survey survey = new Survey("Capstone Check-in");
        survey.setId(1);
        survey.setQuestions(new ArrayList<>());
        survey.setIsOpen(true);
        survey.incrementVersion();
        TextQuestion question1 = new TextQuestion("What is the name of your Capstone?");
        question1.setId(1);
        NumberRangeQuestion question2 = new NumberRangeQuestion("How many group members do you have?");
        question2.setId(2);
        question2.setLowerBound(1.0);
        question2.setUpperBound(10.0);
        MultipleChoiceQuestion question3 = new MultipleChoiceQuestion("What department are you working under?");
        ArrayList<String> choices = new ArrayList<>();
        choices.add("SYSC");
        choices.add("ELEC");
        choices.add("MAAE");
        question3.setChoices(choices);
        question3.setId(3);
        survey.addQuestion(question1);
        survey.addQuestion(question2);
        survey.addQuestion(question3);

        // Create responses for each survey question
        TextResponse response1 = new TextResponse();
        response1.setId(1);
        response1.setResponse("Controlled-Variable Tourniquet");
        NumberRangeResponse response2= new NumberRangeResponse();
        response2.setId(2);
        response2.setResponse(4.0);
        MultipleChoiceResponse response3 = new MultipleChoiceResponse();
        response3.setId(3);
        response3.setResponse(List.of(1));

        // Add responses to corresponding question in survey
        question1.addResponse(response1);
        question2.addResponse(response2);
        question3.addResponse(response3);

        return survey;
    }
}
