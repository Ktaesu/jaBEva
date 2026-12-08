package app.quiz.api;

import app.quiz.api.ApiExceptionHandler.ApiException;
import app.quiz.api.Dtos.CategoryDto;
import app.quiz.api.Dtos.KeywordDto;
import app.quiz.api.Dtos.QuestionDto;
import app.quiz.content.ContentModel.Level;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CatalogController {

    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/categories")
    public List<CategoryDto> categories() {
        return service.catalog();
    }

    @GetMapping("/keywords/{id}")
    public KeywordDto keyword(@PathVariable String id) {
        return service.keyword(id);
    }

    @GetMapping("/keywords/{id}/questions")
    public List<QuestionDto> questions(@PathVariable String id, @RequestParam(required = false) String level) {
        return service.questionsOf(id, parseLevel(level));
    }

    private static Level parseLevel(String level) {
        if (level == null) {
            return null;
        }
        try {
            return Level.valueOf(level);
        } catch (IllegalArgumentException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "bad_request",
                    "level must be one of BASIC, INTERMEDIATE, ADVANCED");
        }
    }
}
