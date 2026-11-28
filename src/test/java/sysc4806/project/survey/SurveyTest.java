package sysc4806.project.survey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sysc4806.project.survey.questions.Question;
import sysc4806.project.survey.questions.TextQuestion;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class SurveyTest {

    Survey survey;

    @BeforeEach
    void setup() {
        survey = new Survey("Test");
        survey.setQuestions(new ArrayList<>());
    }

    @Test
    void replaceQuestion_questionDoesNotExist_throwsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> survey.replaceQuestion(new TextQuestion("What was so important to report about the mill?")));
    }

    @Test
    void findQuestionById_questionDoesNotExist_returnsNull() {
        assertNull(survey.findQuestionById(3));
    }

    @Test
    void deleteQuestion_questionDoesNotExist_throwsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> survey.deleteQuestion(new TextQuestion("What was so important to report about the mill?")));
    }

    @Test
    void findQuestionById_returnsQuestion() {
        Question q = new TextQuestion("Shrubbery");
        q.setId(3);
        survey.addQuestion(q);
        assertEquals(survey.findQuestionById(3), q);
    }
}
