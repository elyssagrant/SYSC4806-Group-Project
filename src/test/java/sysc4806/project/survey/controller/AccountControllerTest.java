package sysc4806.project.survey.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import sysc4806.project.accounts.Account;
import sysc4806.project.accounts.AccountRepository;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureRestTestClient
public class AccountControllerTest {

    @Autowired
    private RestTestClient restTestClient;
    @Autowired
    private AccountRepository accountRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void clearAccounts() {
        accountRepo.deleteAll();
    }

    // Create the form for submitting a login/register
    private MultiValueMap<String, String> credentials(String username, String password) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("username", username);
        form.add("password", password);
        return form;
    }

    //Submit register request
    private void register(String username, String password) {
        restTestClient.post().uri("/user/register")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(credentials(username, password))
                .exchange()
                .expectStatus().isOk();
    }


    @Test
    void testRegisterValidUser() {
        register("alice", "1234");

        Account account = accountRepo.findByUsername("alice").orElseThrow();
        assertNotEquals("1234",account.getPassword());
        assertTrue(passwordEncoder.matches("1234",account.getPassword()));
    }

    @Test
    void testRegisterDuplicateUsername() {
        register("alice", "1234");
        restTestClient.post().uri("/user/register")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(credentials("alice", "1234"))
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void testLoginValid() {
        register("alice", "1234");

        restTestClient.post().uri("/login")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(credentials("alice", "1234"))
                .exchange()
                .expectStatus().is3xxRedirection()
                .expectHeader().valueMatches("Location", ".*/$");
    }

    @Test
    void testLoginWrongPassword() {
        register("alice", "1234");

        restTestClient.post().uri("/login")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(credentials("alice", "blah"))
                .exchange()
                .expectStatus().is3xxRedirection()
                .expectHeader().valueMatches("Location", ".*/login\\?error=true");
    }


    @Test
    void testLoginWrongUsername() {
        restTestClient.post().uri("/login")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(credentials("ghost", "whatever"))
                .exchange()
                .expectStatus().is3xxRedirection()
                .expectHeader().valueMatches("Location", ".*/login\\?error=true");
    }

    @Test
    void testAuthEndpoint() {
        restTestClient.get().uri("/user/auth")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Boolean.class).isEqualTo(false);
    }


}

