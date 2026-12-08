package sysc4806.project.charts;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;

import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import sysc4806.project.survey.Survey;
import sysc4806.project.survey.SurveyRepository;
import sysc4806.project.survey.questions.Question;

/**
 * Helpers for the chart generator tests.
 */
final class ChartBytesTestHelper {

    private ChartBytesTestHelper() {}

    /** Builds a mocked repository that returns a survey containing one question */
    static SurveyRepository repositoryWith(int surveyId, Question question) {
        Survey survey = mock(Survey.class);
        when(survey.getQuestionMap()).thenReturn(Map.of(question.getId(), question));

        SurveyRepository repository = mock(SurveyRepository.class);
        when(repository.findById(surveyId)).thenReturn(Optional.of(survey));
        return repository;
    }

    /** Renders a chart to PNG bytes the same way the generators do */
    static byte[] toPng(JFreeChart chart) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(output, chart, ChartGenerator.CHART_WIDTH, ChartGenerator.CHART_HEIGHT);
        return output.toByteArray();
    }
}
