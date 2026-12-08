package app.quiz.domain;

import app.quiz.content.ContentModel.Level;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface QuestionRepository extends JpaRepository<Question, String> {

    List<Question> findByKeywordIdAndActiveTrueOrderByIdAsc(String keywordId);

    List<Question> findByKeywordIdAndLevelAndActiveTrueOrderByIdAsc(String keywordId, Level level);

    List<Question> findByIdInAndActiveTrue(Collection<String> ids);

    @Query("select q.level as level, count(q) as total from Question q "
            + "where q.keywordId = :keywordId and q.active = true group by q.level")
    List<LevelCount> countActiveByLevel(String keywordId);

    interface LevelCount {
        Level getLevel();

        long getTotal();
    }
}
