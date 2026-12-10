package sysc4806.project.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import sysc4806.project.accounts.Account;
import sysc4806.project.accounts.AccountDTO;
import sysc4806.project.accounts.AccountRepository;
import sysc4806.project.survey.OwnedSurveySummary;
import sysc4806.project.survey.Survey;
import sysc4806.project.survey.SurveyRepository;
import sysc4806.project.survey.SurveySummary;
import sysc4806.project.survey.questions.MultipleChoiceQuestion;
import sysc4806.project.survey.questions.NumberRangeQuestion;
import sysc4806.project.survey.questions.Question;
import sysc4806.project.survey.questions.TextQuestion;
import sysc4806.project.survey.responses.MultipleChoiceResponse;
import sysc4806.project.survey.responses.NumberRangeResponse;
import sysc4806.project.survey.responses.Response;
import sysc4806.project.survey.responses.TextResponse;


@Controller
@RequestMapping("/survey")
public class SurveyResponseController {

    //Need to use a record since when serializing a normal map<string,string> doesn't work for the questions array
    public record SerializedSurvey(String name, int version, Question[] questions, String errors) {}

    public record ResponseRecord(int version, Response[] responses){}

    // Survey repository for database access
    private final SurveyRepository surveyRepo;
    private final AccountRepository accountRepo;

    // Constructor
    public SurveyResponseController(SurveyRepository surveyRepo, AccountRepository accountRepo) {
        this.surveyRepo = surveyRepo;
        this.accountRepo = accountRepo;
    }

    // Show the survey with the given ID
    @GetMapping("/{id}")
    public ResponseEntity<SerializedSurvey> showSurvey(@PathVariable("id") Integer id, Model model) {
    SerializedSurvey response;
        try {
            Survey survey = surveyRepo.findById(id).orElseThrow(); // load survey from database
            if(survey.getIsOpen()) {
                model.addAttribute("survey", survey);
                Question[] questions = survey.getQuestions().toArray(new Question[0]);
                response = new SerializedSurvey(survey.getTitle(), survey.getVersion(), questions, null);
            }
            else {
                return ResponseEntity.badRequest().body(new SerializedSurvey(null, 0, null, "This survey has already been closed"));
            }
        } catch (Exception e) {
            System.out.println("There was an error sending the survey: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }

    // Not for Milestone 1
    public String openNewSurvey(Integer id, Model model) {
        return null;
    }

    // Submit responses for a survey with a given id
    @PostMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, String>> submitResponse(@PathVariable("id") Integer id,
                                               @RequestBody ResponseRecord responses,
                                               Model model) {
        Map<String, String> errors = new HashMap<>();
        try {
            Survey survey = surveyRepo.findById(id).orElseThrow();
            // Validate version - if the numbers are not the same, then the edit is invalid
            if(!survey.getIsOpen()){
                return ResponseEntity.badRequest().body(Map.of("message", "Cannot submit responses, as survey is closed"));
            }
            if (survey.getVersion() != responses.version()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Invalid form version: An edit may have already been made during this session."));
            }

            for(Response response: responses.responses()) {
                /*
                 * The id of the response needs to be null when saved. The response's given Id will thus
                 * be the ID of the question it belongs to.
                 */
                Question question = survey.findQuestionById(response.getId());
                if(question == null){
                    throw new IllegalStateException("Cannot find related question for given response ID");
                }
                response.setId(null);

                //Check to ensure the response is well-formed
                String error = SurveyEditValidator.checkResponse(question, response);
                if(error != null) {
                    errors.put(question.getId().toString(), error);
                    continue;
                }

                //Add the response to the question
                if (question instanceof TextQuestion) {
                    ((TextQuestion) question).addResponse((TextResponse) response);
                } else if (question instanceof NumberRangeQuestion) {
                    ((NumberRangeQuestion) question).addResponse((NumberRangeResponse) response);
                } else if (question instanceof MultipleChoiceQuestion) {
                    ((MultipleChoiceQuestion) question).addResponse((MultipleChoiceResponse) response);
                } else {
                    throw new IllegalArgumentException("No suitable question format found");
                }
            }

            if(!errors.isEmpty()) {
                errors.put("message", "Some responses were not properly formatted");
                return ResponseEntity.unprocessableContent().body(errors);
            }

            //Save the survey with the new responses
            surveyRepo.save(survey);
        }catch (ClassCastException e) {
            return ResponseEntity.unprocessableContent().body(Map.of("message", "Invalid response format provided for the given survey"));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.accepted().body(null);
    }

    @GetMapping
    public ResponseEntity<List<SurveySummary>> listSurveys(
            @RequestParam(name="pageNumber", required = true) int pageNumber,
            @RequestParam(name="pageSize", required = true) int pageSize) {

        // Sanitize page Numbers
        if (pageNumber < 0) {pageNumber = 0;}
        if (pageSize < 1) {pageSize = 1;}

        List<SurveySummary> summaries = new ArrayList<>();

        // Add the page
        int currentIndex = 0;
        int numAdded = 0;
        for (Survey survey : surveyRepo.findAll()) {
            if (currentIndex >= pageSize*pageNumber) {
                if (numAdded < pageSize) {
                    summaries.add(new SurveySummary(survey));
                    numAdded++;
                }
            }
            currentIndex++;
        }
        return ResponseEntity.ok(summaries);
    }

    @GetMapping("/account/owned")
    public ResponseEntity<List<OwnedSurveySummary>> showSurvey(
        @AuthenticationPrincipal AccountDTO user,
        @RequestParam(name="pageNumber", required = true) int pageNumber,
        @RequestParam(name="pageSize", required = true) int pageSize) {

        List<OwnedSurveySummary> response = new ArrayList<>();
        Account account = accountRepo.findById(user.id()).orElseThrow();

        // Sanitize page Numbers
        if (pageNumber < 0) {pageNumber = 0;}
        if (pageSize < 1) {pageSize = 1;}
        int currentIndex = 0;
        int numAdded = 0;

        for (Survey survey : account.getOwnedSurveys()) {
            if (currentIndex >= pageSize*pageNumber) {
                if (numAdded < pageSize) {
                    response.add(new OwnedSurveySummary(survey));
                    numAdded++;
                }
            }
            currentIndex++;
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/account/allOwned")
    public ResponseEntity<List<OwnedSurveySummary>> showSurvey(
            @AuthenticationPrincipal AccountDTO user) {

        List<OwnedSurveySummary> response = new ArrayList<>();
        Account account = accountRepo.findById(user.id()).orElseThrow();

        for (Survey survey : account.getOwnedSurveys()) {
            response.add(new OwnedSurveySummary(survey));
        }

        return ResponseEntity.ok(response);
    }
}


