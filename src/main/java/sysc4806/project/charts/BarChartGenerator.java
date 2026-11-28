package sysc4806.project.charts;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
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
import java.util.Map;

@Component("barChart")
public class BarChartGenerator extends PieChartGenerator implements MultipleChoiceChart {
    public BarChartGenerator(SurveyRepository surveyRepository) {
        super(surveyRepository);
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
        DefaultCategoryDataset barChartData = new DefaultCategoryDataset();
        for (Object key : dataset.getKeys()) {
            barChartData.addValue(dataset.getValue((String) key), "Responses", (String) key);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                this.title,
                "Choice",
                "Count",    // include legend
                barChartData            // generate tooltips
                ); // no URLs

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
