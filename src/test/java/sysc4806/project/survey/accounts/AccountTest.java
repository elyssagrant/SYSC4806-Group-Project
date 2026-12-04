package sysc4806.project.survey.accounts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sysc4806.project.accounts.Account;
import sysc4806.project.survey.responses.MultipleChoiceResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class AccountTest {
    Account account;
    @BeforeEach
    void setup(){
        account = new Account();
    }

    @Test
    void test_setAndGetId(){
        account.setId(1);
        assertEquals(1,account.getId());
    }

    @Test
    void test_setAndGetPassword() {
        account.setPassword("password");
        assertEquals("password",account.getPassword());
    }

    @Test
    void test_setAndGetUsername(){
        account.setUsername("username");
        assertEquals("username",account.getUsername());
    }
}
