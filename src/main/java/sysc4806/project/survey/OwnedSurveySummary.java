package sysc4806.project.survey;

import java.time.Instant;

public record OwnedSurveySummary(
    Integer id,
    String title, 
    Integer numberOfResponses, 
    Integer numberOfQuestions,
    Instant dateCreated,
    String open
) {

    public OwnedSurveySummary(Survey survey) {
        this(
            survey.getId(),
            survey.getTitle(),
            survey.getNumberOfResponses(),
            survey.getQuestions().size(),
            survey.getCreationDate(),
            survey.getIsOpen() ? "True" : "False"
        );
    }
}
