package sysc4806.project.charts;

import java.util.ArrayList;

import org.jfree.chart.ChartFactory;
import org.jfree.data.general.DefaultPieDataset;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import org.junit.jupiter.api.Test;

import sysc4806.project.survey.questions.MultipleChoiceQuestion;
import sysc4806.project.survey.responses.MultipleChoiceResponse;

public class PieChartGeneratorTest {

    // Test that the generated pie chart bytes match a chart built directly from the expected data
    @Test
    void test_generateChartMatchesExpectedBytes() throws Exception {
        MultipleChoiceQuestion question = new MultipleChoiceQuestion("Favourite colour?");
        question.setId(1);

        ArrayList<String> choices = new ArrayList<>();
        choices.add("Red");
        choices.add("Blue");
        question.setChoices(choices);

        MultipleChoiceResponse r1 = new MultipleChoiceResponse();
        ArrayList<Integer> r1Answer = new ArrayList<>();
        r1Answer.add(0);
        r1.setResponse(r1Answer);

        MultipleChoiceResponse r2 = new MultipleChoiceResponse();
        ArrayList<Integer> r2Answer = new ArrayList<>();
        r2Answer.add(1);
        r2.setResponse(r2Answer);

        MultipleChoiceResponse r3 = new MultipleChoiceResponse();
        ArrayList<Integer> r3Answer = new ArrayList<>();
        r3Answer.add(1);
        r3.setResponse(r3Answer);

        ArrayList<MultipleChoiceResponse> responses = new ArrayList<>();
        responses.add(r1);
        responses.add(r2);
        responses.add(r3);
        question.setResponses(responses);

        PieChartGenerator generator = new PieChartGenerator(ChartBytesTestHelper.repositoryWith(1, question));
        byte[] actual = generator.generateChart(1, 1);

        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        dataset.setValue("Red", 1);
        dataset.setValue("Blue", 2);
        byte[] expected = ChartBytesTestHelper.toPng(
                ChartFactory.createPieChart("Favourite colour?", dataset, true, true, false));

        assertArrayEquals(expected, actual);
    }
}
