package app.quiz.domain;

import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionStatRepository extends JpaRepository<QuestionStat, String> {
}
