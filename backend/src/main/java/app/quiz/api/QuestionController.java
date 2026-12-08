package app.quiz.api;

import app.quiz.api.ApiExceptionHandler.ApiException;
import app.quiz.api.Dtos.AnswerRequest;
import app.quiz.api.Dtos.AnswerResult;
import app.quiz.api.Dtos.BatchRequest;
import app.quiz.api.Dtos.QuestionDto;
import app.quiz.grading.GradingService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    static final int MAX_BATCH = 100;

    private final CatalogService service;

    private final GradingService grading;

    public QuestionController(CatalogService service, GradingService grading) {
        this.service = service;
        this.grading = grading;
    }

    @PostMapping("/{id}/answer")
    public AnswerResult answer(@PathVariable String id, @RequestBody AnswerRequest request) {
        return grading.grade(id, request);
    }

    @PostMapping("/batch")
    public List<QuestionDto> batch(@RequestBody BatchRequest request) {
        List<String> ids = request.ids();
        if (ids == null || ids.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "bad_request", "ids must be a non-empty array");
        }
        if (ids.size() > MAX_BATCH) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "bad_request", "at most " + MAX_BATCH + " ids allowed");
        }
        if (ids.stream().anyMatch(id -> id == null || id.isBlank())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "bad_request", "ids must be non-blank strings");
        }
        return service.batch(ids);
    }
}
