package sysc4806.project.accounts;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import sysc4806.project.survey.Survey;

@Entity 
public class Account {

    @Id 
    @GeneratedValue 
    private int id;

    @Column(unique = true, nullable = false, length = 30)
    private String username;
    @Column(nullable = false, length = 100)
    private String password;

    @OneToMany
    @JoinColumn(name = "survey_id")
    private List<Survey> ownedSurveys;

    public Account() {
        username = "";
        password = "";
        ownedSurveys = new ArrayList<>();
    }

    /* Getters */
    
    public int getId() {
        return id;
    }
    
    public String getPassword() {
        return password;
    }

    public String getUsername() {
        return username;
    }

    public List<Survey> getOwnedSurveys() {
        return this.ownedSurveys;
    }

    /* Setters */

    public void setId(int id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void addToOwnedSurveys(Survey ownedSurvey) {
        this.ownedSurveys.add(ownedSurvey);
    }
}
