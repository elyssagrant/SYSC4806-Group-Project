package sysc4806.project.survey.controller;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

import sysc4806.project.controller.SurveyEditValidator;
import sysc4806.project.survey.questions.MultipleChoiceQuestion;
import sysc4806.project.survey.questions.NumberRangeQuestion;
import sysc4806.project.survey.questions.TextQuestion;
import sysc4806.project.survey.responses.MultipleChoiceResponse;
import sysc4806.project.survey.responses.NumberRangeResponse;
import sysc4806.project.survey.responses.TextResponse;

public class SurveyEditValidatorTest {

    // Helpers to create questions and responses

    private TextQuestion textQuestion() {
        TextQuestion q = new TextQuestion("Comments?");
        q.setId(1);
        return q;
    }

    private NumberRangeQuestion rangeQuestion(double lower, double upper) {
        NumberRangeQuestion q = new NumberRangeQuestion("Rate it");
        q.setId(2);
        q.setLowerBound(lower);
        q.setUpperBound(upper);
        return q;
    }

    private MultipleChoiceQuestion choiceQuestion(String... choices) {
        MultipleChoiceQuestion q = new MultipleChoiceQuestion("Pick one");
        q.setId(3);
        q.setChoices(new ArrayList<>(List.of(choices)));
        return q;
    }

    private NumberRangeResponse rangeResponse(double value) {
        NumberRangeResponse r = new NumberRangeResponse();
        r.setResponse(value);
        return r;
    }

    private MultipleChoiceResponse choiceResponse(Integer... selections) {
        MultipleChoiceResponse r = new MultipleChoiceResponse();
        r.setResponse(new ArrayList<>(List.of(selections)));
        return r;
    }

    // Test that a question without an id is rejected
    @Test
    void test_checkQuestion_missingId() {
        assertEquals("Question missing id", SurveyEditValidator.checkQuestion(new TextQuestion("Comments?")));
    }

    // Test that a text question without text is rejected
    @Test
    void test_checkQuestion_textMissingValue() {
        TextQuestion q = textQuestion();
        q.setQuestionText(null);
        assertEquals("Missing value", SurveyEditValidator.checkQuestion(q));
    }

    // Test that a valid number range question passes
    @Test
    void test_checkQuestion_validRange() {
        assertNull(SurveyEditValidator.checkQuestion(rangeQuestion(1, 10)));
    }

    // Test that a number range question with a missing bound is rejected
    @Test
    void test_checkQuestion_rangeMissingValue() {
        NumberRangeQuestion q = rangeQuestion(1, 10);
        q.setUpperBound(null);
        assertEquals("Missing value", SurveyEditValidator.checkQuestion(q));
    }

    // Test that lower bound >= upper bound is rejected
    @Test
    void test_checkQuestion_rangeInvalidBounds() {
        assertEquals("LowerBound cannot be >= UpperBound", SurveyEditValidator.checkQuestion(rangeQuestion(5, 5)));
        assertEquals("LowerBound cannot be >= UpperBound", SurveyEditValidator.checkQuestion(rangeQuestion(10, 1)));
    }

    // Test that a multiple choice question with null choices is rejected
    @Test
    void test_checkQuestion_choiceMissingValue() {
        MultipleChoiceQuestion q = choiceQuestion("A", "B");
        q.setChoices(null);
        assertEquals("Missing value", SurveyEditValidator.checkQuestion(q));
    }

    // Test that fewer than two choices is rejected
    @Test
    void test_checkQuestion_tooFewChoices() {
        assertEquals("Number of choices may not be less than 2", SurveyEditValidator.checkQuestion(choiceQuestion("A")));
    }

    // Test that a text response without content is rejected
    @Test
    void test_checkResponse_textMissing() {
        assertEquals("Missing response", SurveyEditValidator.checkResponse(textQuestion(), new TextResponse()));
    }

    // Test that a decimal is rejected
    @Test
    void test_checkResponse_rangeDecimalNotAllowed() {
        assertEquals("Response cannot be a decimal number",
                SurveyEditValidator.checkResponse(rangeQuestion(1, 10), rangeResponse(2.5)));
    }

    // Test that values outside the range are rejected
    @Test
    void test_checkResponse_rangeOutOfBounds() {
        NumberRangeQuestion q = rangeQuestion(1, 10);
        assertEquals("Response outside of allowed range", SurveyEditValidator.checkResponse(q, rangeResponse(0)));
        assertEquals("Response outside of allowed range", SurveyEditValidator.checkResponse(q, rangeResponse(11)));
    }

    // Test that null or empty selections are rejected
    @Test
    void test_checkResponse_choiceMissing() {
        MultipleChoiceQuestion q = choiceQuestion("A", "B");
        assertEquals("Missing response", SurveyEditValidator.checkResponse(q, new MultipleChoiceResponse()));
        assertEquals("Missing response", SurveyEditValidator.checkResponse(q, choiceResponse()));
    }

    // Test that multiple selections are rejected when the toggle is off
    @Test
    void test_checkResponse_multipleSelectionsNotAllowed() {
        assertEquals("Only one choice may be selected",
                SurveyEditValidator.checkResponse(choiceQuestion("A", "B"), choiceResponse(0, 1)));
    }
    
    // Test that out-of-range selection indices are rejected
    @Test
    void test_checkResponse_invalidSelection() {
        MultipleChoiceQuestion q = choiceQuestion("A", "B");
        assertEquals("Invalid multiple choice selection", SurveyEditValidator.checkResponse(q, choiceResponse(2)));
        assertEquals("Invalid multiple choice selection", SurveyEditValidator.checkResponse(q, choiceResponse(-1)));
    }
}
