package sysc4806.project.charts;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class ChartGeneratorTest {
    // Test that the chart width and height are correct
    @Test
    void test_chartDimensions() {
        assertEquals(600, ChartGenerator.CHART_WIDTH);
        assertEquals(600, ChartGenerator.CHART_HEIGHT);
    }

    // Test that a subclass's generateChart implementation returns the expected byte array
    @Test
    void test_subclassCanImplementGenerateChart() {
        ChartGenerator generator = new ChartGenerator() {
            @Override
            public byte[] generateChart(Integer surveyId, Integer questionId) {
                return new byte[]{1, 2, 3};
            }
        };
        assertArrayEquals(new byte[]{1, 2, 3}, generator.generateChart(1, 1));
    }
}
