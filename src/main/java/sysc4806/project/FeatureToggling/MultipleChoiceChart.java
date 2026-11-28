package sysc4806.project.FeatureToggling;

import org.ff4j.aop.Flip;
import sysc4806.project.charts.ChartGenerator;

//Toggle betwen using a pie chart and a bar graph for multiple choice questions
public interface MultipleChoiceChart {
    @Flip(name = "multipleChoiceChart", alterBean = "barChart")
    byte[] generateChart(Integer surveyId, Integer questionId);
}

