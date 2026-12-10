package sysc4806.project.survey;

import java.time.Instant;

public record SurveySummary(
    Integer id, 
    String title, 
    String author,
    Integer numberOfResponses, 
    Integer numberOfQuestions,
    Instant dateCreated) {
    
    public SurveySummary(Survey survey) {
        this(
            survey.getId(),
            survey.getTitle(),
            survey.getOwner().getUsername(),
            survey.getNumberOfResponses(),
            survey.getQuestions().size(),
            survey.getCreationDate()
        );
    }
}

