package app.quiz.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "question_stat")
public class QuestionStat {

    @Id
    @Column(name = "question_id")
    private String questionId;

    @Column(nullable = false)
    private long attempts;

    @Column(nullable = false)
    private long corrects;

    protected QuestionStat() {
    }

    public QuestionStat(String questionId) {
        this.questionId = questionId;
    }

    public String getQuestionId() { return questionId; }
    public long getAttempts() { return attempts; }
    public long getCorrects() { return corrects; }
}
