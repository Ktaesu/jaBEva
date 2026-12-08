package app.quiz.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface QuestionStatRepository extends JpaRepository<QuestionStat, String> {

    @Modifying
    @Query("update QuestionStat s set s.attempts = s.attempts + 1 where s.questionId = :questionId")
    int recordWrongAttempt(String questionId);

    @Modifying
    @Query("update QuestionStat s set s.attempts = s.attempts + 1, s.corrects = s.corrects + 1 "
            + "where s.questionId = :questionId")
    int recordCorrectAttempt(String questionId);
}
