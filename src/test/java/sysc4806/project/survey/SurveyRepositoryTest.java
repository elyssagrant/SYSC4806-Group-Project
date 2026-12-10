package sysc4806.project.survey;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import sysc4806.project.accounts.Account;
import sysc4806.project.accounts.AccountRepository;

@DataJpaTest
public class SurveyRepositoryTest {

    @Autowired
    private SurveyRepository surveyRepository;
    @Autowired
    private AccountRepository accountRepository;

    private Survey newSurvey(String title) {
        Survey survey = new Survey(title);
        Account account = new Account();
        account.setUsername("test");
        account.setPassword("test");
        accountRepository.save(account);
        survey.setOwner(account);
        survey.setQuestions(new ArrayList<>());
        return survey;
    }

    // Test that a saved survey gets an id and tests retrieving the survey using said id
    @Test
    void test_saveAndFindById() {
        Survey saved = surveyRepository.save(newSurvey("Saved"));
        assertNotNull(saved.getId());

        Optional<Survey> found = surveyRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("Saved", found.get().getTitle());
    }

    // Test that surveys no longer exist after being deleted
    @Test
    void test_delete() {
        Survey saved = surveyRepository.save(newSurvey("ToDelete"));
        surveyRepository.deleteById(saved.getId());
        assertFalse(surveyRepository.existsById(saved.getId()));
    }
}
