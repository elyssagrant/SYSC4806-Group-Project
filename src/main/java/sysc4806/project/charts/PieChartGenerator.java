package sysc4806.project.charts;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;
import org.springframework.stereotype.Component;
import sysc4806.project.FeatureToggling.MultipleChoiceChart;
import sysc4806.project.survey.Survey;
import sysc4806.project.survey.SurveyRepository;
import sysc4806.project.survey.questions.MultipleChoiceQuestion;
import sysc4806.project.survey.questions.Question;
import sysc4806.project.survey.responses.MultipleChoiceResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Renders a pie chart representation of the responses for
 * choice-style questions.
 */
@Component("pieChart")
public class PieChartGenerator extends ChartGenerator implements MultipleChoiceChart {

    protected String title;
    protected final DefaultPieDataset<String> dataset;
    protected final SurveyRepository surveyRepository;

    public PieChartGenerator(SurveyRepository surveyRepository) {
        this.surveyRepository = surveyRepository;
        title = "";
        dataset = new DefaultPieDataset<String>();
    }

    /**
     * Analyzes information from question entry in survey repo to
     * extract pie chart title and frequencies.
     */
    protected void extractChartDetails(Integer surveyId, Integer questionId) {
        dataset.clear();

        // Query survey repo for survey of interest
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new IllegalArgumentException("Survey not found"));

        // Get question of interest from survey
        Question question = survey.getQuestionMap().get(questionId);

        // Create dataset of responses
        if (question != null && question instanceof MultipleChoiceQuestion multipleChoiceQuestion) {
            this.title = multipleChoiceQuestion.getQuestionText();

            // Count instances of each response
            ArrayList<MultipleChoiceResponse> responses =  new ArrayList<>(multipleChoiceQuestion.getResponses());
            HashMap<String, Integer> responseCount = new HashMap<>();
            List<String> choices = multipleChoiceQuestion.getChoices();
            int[] counts = new int[choices.size()];
            for (MultipleChoiceResponse r : multipleChoiceQuestion.getResponses()) {
                for (Integer index : r.getResponse()) {
                    if (index != null && index >= 0 && index < counts.length) {
                        counts[index]++;
                    }
                }
            }
            for (int i = 0; i < choices.size(); i++) {
                this.dataset.setValue(choices.get(i), counts[i]);
            }

            // Add responses and corresponding counts to dataset
            for(Map.Entry<String, Integer> entry : responseCount.entrySet()) {
                this.dataset.setValue(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * Generates a pie chart representation for a particular
     * question's responses.
     *
     * @param surveyId The survey of interest's ID number
     * @param questionId The question of interest's ID number
     */
    @Override
    public byte[] generateChart(Integer surveyId, Integer questionId) {

        // Get dataset for chart
        extractChartDetails(surveyId, questionId);

        //Generate chart
        JFreeChart chart = ChartFactory.createPieChart(
                this.title,
                dataset,
                true,    // include legend
                true,           // generate tooltips
                false);         // no URLs

        //Convert to PNG
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            ChartUtils.writeChartAsPNG(output,
                    chart,
                    ChartGenerator.CHART_WIDTH,
                    ChartGenerator.CHART_HEIGHT);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return output.toByteArray();
    }

}
