package app.quiz.domain;

import app.quiz.content.ContentModel.Choice;
import app.quiz.content.ContentModel.Level;
import app.quiz.content.ContentModel.QType;
import app.quiz.content.ContentModel.RubricItem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "question")
public class Question {

    @Id
    private String id;

    @Column(name = "keyword_id", nullable = false)
    private String keywordId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Level level;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QType type;

    @Column(nullable = false)
    private String body;

    @Column(nullable = false)
    private String explanation;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<Choice> choices;

    @Column(name = "correct_choice")
    private String correctChoice;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "accepted_answers")
    private List<String> acceptedAnswers;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<RubricItem> rubric;

    @Column(name = "model_answer")
    private String modelAnswer;

    @Column(name = "content_hash", nullable = false)
    private String contentHash;

    @Column(nullable = false)
    private boolean active = true;

    protected Question() {
    }

    public Question(String id) {
        this.id = id;
    }

    public String getId() { return id; }
    public String getKeywordId() { return keywordId; }
    public Level getLevel() { return level; }
    public QType getType() { return type; }
    public String getBody() { return body; }
    public String getExplanation() { return explanation; }
    public List<Choice> getChoices() { return choices; }
    public String getCorrectChoice() { return correctChoice; }
    public List<String> getAcceptedAnswers() { return acceptedAnswers; }
    public List<RubricItem> getRubric() { return rubric; }
    public String getModelAnswer() { return modelAnswer; }
    public String getContentHash() { return contentHash; }
    public boolean isActive() { return active; }

    public void setKeywordId(String keywordId) { this.keywordId = keywordId; }
    public void setLevel(Level level) { this.level = level; }
    public void setType(QType type) { this.type = type; }
    public void setBody(String body) { this.body = body; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public void setChoices(List<Choice> choices) { this.choices = choices; }
    public void setCorrectChoice(String correctChoice) { this.correctChoice = correctChoice; }
    public void setAcceptedAnswers(List<String> acceptedAnswers) { this.acceptedAnswers = acceptedAnswers; }
    public void setRubric(List<RubricItem> rubric) { this.rubric = rubric; }
    public void setModelAnswer(String modelAnswer) { this.modelAnswer = modelAnswer; }
    public void setContentHash(String contentHash) { this.contentHash = contentHash; }
    public void setActive(boolean active) { this.active = active; }
}
