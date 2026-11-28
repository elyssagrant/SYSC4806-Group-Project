package sysc4806.project.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import sysc4806.project.charts.QuestionResult;
import sysc4806.project.charts.SurveyResultsGenerator;
import sysc4806.project.survey.SurveyRepository;

import java.util.List;

@Controller
@RequestMapping("/survey")
public class MetricsController {

    // Survey repository for database access
    private final SurveyResultsGenerator surveyResultGenerator;


    // Constructor and initialize survey repository
    public MetricsController(SurveyResultsGenerator surveyResultGenerator) {
        this.surveyResultGenerator = surveyResultGenerator;
    }

    @GetMapping("/{id}/metrics")
    public ResponseEntity<List<QuestionResult>> getMetrics(
            @PathVariable Integer id) {

        List<QuestionResult> response = surveyResultGenerator.generateResults(id);
        return ResponseEntity.ok(response);
    }
}
