package sysc4806.project.survey;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PostLoad;
import jakarta.persistence.Transient;
import sysc4806.project.accounts.Account;
import sysc4806.project.survey.questions.Question;

@Entity
public class Survey {

    @Id
    @GeneratedValue
    private Integer id;

    private String title;

    private Boolean isOpen;

    // This value is used to guard against invalid edits.
    private int version;

    // The owner of the account - lazy means the owner won't be loaded until we access it in the code
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id")
    private Account owner;

    private final Instant creationDate;


    /**
        This makes sure that all questions inside this list are persisted, and that if the survey gets removed,
        so do the owned questions.
        The join column adds a foreign key to the questions
    */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "response_id")
    private List<Question> questions;

    // This is a read-only map that allows us to do operations in O(1) instead of iterating through a list
    // It gets loaded whenever we take something out of the database
    @Transient 
    private Map<Integer, Question> questionMap;

    public Survey(){
        questionMap = new HashMap<>();
        isOpen = false;
        title = "";
        version = 0;
        creationDate = Instant.now();
    }

    public Survey(Account account) {
        owner = account;
        questionMap = new HashMap<>();
        isOpen = false;
        title = "";
        version = 0;
        creationDate = Instant.now();
    }

    public Survey(String title){
        questionMap = new HashMap<>();
        isOpen = false;
        this.title = title;
        version = 0;
        creationDate = Instant.now();
    }

    @PostLoad 
    private void buildMap() {
        questionMap = new HashMap<>();
        for (Question q : questions) {
            questionMap.put(q.getId(), q);
        }
    }

    // *** GETTERS ***

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Boolean getIsOpen() {
        return isOpen;
    }

    public Map<Integer, Question> getQuestionMap() {
        return questionMap;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public int getVersion() {
        return version;
    }

    public Instant getCreationDate() {
        return creationDate;
    }

    public Account getOwner() {
        return owner;
    }

    // *** SETTERS ***

    public void setId(Integer id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setIsOpen(Boolean isOpen) {
        this.isOpen = isOpen;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }

    public void setOwner(Account account) {
        this.owner = account;
    }

    // *** ADDITIONAL METHODS ***

    public void addQuestion(Question question) {
        this.questions.add(question);
    }

    // The reason I have to replace each field individually is because
    // doing a create and delete at the same time throws errors
    public void replaceQuestion(Question question) {
        Question replacedQuestion = this.questionMap.get(question.getId());
        if (replacedQuestion == null) {
            throw new IllegalArgumentException(
                        "No question with id " + question.getId() + "in survey " + this.id);
        }
        replacedQuestion.copy(question);
    }

    public void deleteQuestion(Question question) {
        Question deletedQuestion = this.questionMap.get(question.getId());
        if (deletedQuestion == null) {
             throw new IllegalArgumentException(
                        "No question with id " + question.getId() + "in survey " + this.id);
        }
        this.questions.removeIf(q -> Objects.equals(q.getId(), question.getId()));
    }

    // Should be called on making an edit to the survey.
    public void incrementVersion() {
        this.version++;
    }

    public Question findQuestionById(Integer id) {
        for(Question question: questions) {
            if(Objects.equals(question.getId(), id)){
                return question;
            }
        }
        return null;
    }

    // get the number of responses for survey
    public Integer getNumberOfResponses(){

        // make sure the survey has questions first to avoid errors
        if (questions.isEmpty()) {
            return 0;
        }

        Integer expectedResponses = questions.get(0).getNumberOfResponses();
        // make sure that the number of responses is not somehow negative
        if (expectedResponses < 0) {
            throw new IllegalStateException("Response count is negative: " + expectedResponses);
        }

        // check that the rest of the questions have the same number of responses
        for (int i = 1; i < questions.size(); i++) {
            int actualResponses = questions.get(i).getNumberOfResponses();
            if (actualResponses != expectedResponses) {
                throw new IllegalStateException(
                        "Question " + (i + 1) + " has " + actualResponses
                                + " responses, but question 1 has " + expectedResponses + ".");
            }
        }

        return expectedResponses;
    }
}
