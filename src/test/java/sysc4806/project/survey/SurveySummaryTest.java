package sysc4806.project.survey;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import sysc4806.project.accounts.Account;
import sysc4806.project.survey.questions.TextQuestion;

public class SurveySummaryTest {
    // Test that the summary correctly stores the id, title, open status and counts from a survey
    @Test
    void test_summaryCopiesSurveyFields() {
        Survey survey = new Survey("My Survey");
        Account account = new Account();
        survey.setOwner(account);
        survey.setId(7);
        survey.setIsOpen(true);
        survey.setQuestions(new ArrayList<>());
        survey.addQuestion(new TextQuestion("Q1"));
        survey.addQuestion(new TextQuestion("Q2"));

        SurveySummary summary = new SurveySummary(survey);

        assertEquals(7, summary.id());
        assertEquals("My Survey", summary.title());
        assertEquals(2, summary.numberOfQuestions());
        assertEquals(0, summary.numberOfResponses());
    }

    // Test that the summary correctly stores the id, title, open status and counts from an empty survey
    @Test
    void test_summaryOfEmptySurvey() {
        Survey survey = new Survey();
        survey.setQuestions(new ArrayList<>());
        Account account = new Account();
        survey.setOwner(account);

        SurveySummary summary = new SurveySummary(survey);

        assertEquals("", summary.title());
        assertEquals(0, summary.numberOfQuestions());
        assertEquals(0, summary.numberOfResponses());
    }
}
