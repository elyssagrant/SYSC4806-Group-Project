package sysc4806.project.charts;

import java.util.ArrayList;

import org.jfree.chart.ChartFactory;
import org.jfree.data.category.DefaultCategoryDataset;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import org.junit.jupiter.api.Test;

import sysc4806.project.survey.questions.NumberRangeQuestion;
import sysc4806.project.survey.responses.NumberRangeResponse;

public class HistogramGeneratorTest {

    // Test that the generated histogram bytes match a chart built directly from the expected data
    @Test
    void test_generateChartMatchesExpectedBytes() throws Exception {
        NumberRangeQuestion question = new NumberRangeQuestion("Rate 1-9");
        question.setId(1);
        question.setLowerBound(1.0);
        question.setUpperBound(9.0);
        NumberRangeResponse r1 = new NumberRangeResponse();
        r1.setResponse(2.0);
        NumberRangeResponse r2 = new NumberRangeResponse();
        r2.setResponse(5.0);
        NumberRangeResponse r3 = new NumberRangeResponse();
        r3.setResponse(9.0);
        NumberRangeResponse r4 = new NumberRangeResponse();
        r4.setResponse(8.0);
        
        ArrayList<NumberRangeResponse> responses = new ArrayList<>();
        responses.add(r1);
        responses.add(r2);
        responses.add(r3);
        responses.add(r4);
        question.setResponses(responses);

        HistogramGenerator generator = new HistogramGenerator(ChartBytesTestHelper.repositoryWith(1, question));
        byte[] actual = generator.generateChart(1, 1);

        // Range 1-9 splits into 1-3, 4-6, 7-9
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(1, "Range", "1.0-3.0");
        dataset.addValue(1, "Range", "4.0-6.0");
        dataset.addValue(2, "Range", "7.0-9.0");
        byte[] expected = ChartBytesTestHelper.toPng(
                ChartFactory.createBarChart("Rate 1-9", "Sub-Range", "Count", dataset));

        assertArrayEquals(expected, actual);
    }
}
