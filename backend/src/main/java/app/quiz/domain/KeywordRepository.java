package app.quiz.domain;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KeywordRepository extends JpaRepository<Keyword, String> {

    List<Keyword> findAllByOrderBySortOrderAscIdAsc();
}
