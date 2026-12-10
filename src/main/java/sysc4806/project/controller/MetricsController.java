package sysc4806.project.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import sysc4806.project.accounts.Account;
import sysc4806.project.accounts.AccountDTO;
import sysc4806.project.accounts.AccountRepository;
import sysc4806.project.charts.QuestionResult;
import sysc4806.project.charts.SurveyResultsGenerator;
import sysc4806.project.survey.Survey;
import sysc4806.project.survey.SurveyRepository;

@Controller
@RequestMapping("/survey")
public class MetricsController {

    // Survey repository for database access
    private final SurveyResultsGenerator surveyResultGenerator;
    private final AccountRepository accountRepo;
    private final SurveyRepository surveyRepo;


    // Constructor and initialize survey repository
    public MetricsController(SurveyResultsGenerator surveyResultGenerator, 
        AccountRepository accountRepo,
        SurveyRepository surveyRepo) {
        this.surveyResultGenerator = surveyResultGenerator;
        this.accountRepo = accountRepo;
        this.surveyRepo = surveyRepo;
    }

    @GetMapping("/{id}/metrics")
    public ResponseEntity<List<QuestionResult>> getMetrics(
            @PathVariable Integer id,
            @AuthenticationPrincipal AccountDTO user) {

        // Get the user's account
        Account account = this.accountRepo.findById(user.id()).orElseThrow();
        // Check if the user owns the survey
        for (Survey survey : account.getOwnedSurveys()) {
            if (survey.getId().equals(id)) {
                List<QuestionResult> response = surveyResultGenerator.generateResults(id);
                return ResponseEntity.ok(response);
            }
        }
        // If they do not, return resource forbidden - react to this on the frontend
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
}
