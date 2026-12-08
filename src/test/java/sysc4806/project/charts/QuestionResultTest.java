package sysc4806.project.charts;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class QuestionResultTest {
    // Test that the getters correctly return values
    @Test
    void test_chartResultGetters() {
        QuestionResult result = new QuestionResult(1, "MultipleChoice", "Pick one", "base64data", null);
        assertEquals(1, result.getQuestionId());
        assertEquals("MultipleChoice", result.getType());
        assertEquals("Pick one", result.getQuestionText());
        assertEquals("base64data", result.getChart());
        assertNull(result.getTextResponses());
    }

    // Test that a text-type only returns a list of text responses.
    @Test
    void test_textResultGetters() {
        ArrayList<String> textResponses = new ArrayList<>();
        textResponses.add("a");
        textResponses.add("b");
        QuestionResult result = new QuestionResult(2, "Text", "Comments?", null, textResponses);
        assertNull(result.getChart());

        ArrayList<String> expected = new ArrayList<>();
        expected.add("a");
        expected.add("b");
        assertEquals(expected, result.getTextResponses());
    }
}
