package app.quiz.grading;

import app.quiz.api.ApiExceptionHandler.ApiException;
import app.quiz.api.Dtos.AnswerRequest;
import app.quiz.api.Dtos.AnswerResult;
import app.quiz.content.ContentModel.Choice;
import app.quiz.domain.Question;
import app.quiz.domain.QuestionRepository;
import app.quiz.domain.QuestionStatRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GradingService {

    static final int MAX_TEXT_LENGTH = 200;

    private final QuestionRepository questions;
    private final QuestionStatRepository stats;

    public GradingService(QuestionRepository questions, QuestionStatRepository stats) {
        this.questions = questions;
        this.stats = stats;
    }

    @Transactional
    public AnswerResult grade(String questionId, AnswerRequest request) {
        Question q = questions.findById(questionId)
                .filter(Question::isActive)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found",
                        "question not found: " + questionId));

        AnswerResult result = switch (q.getType()) {
            case CHOICE -> gradeChoice(q, request);
            case SHORT -> gradeShort(q, request);
            case ESSAY -> throw badRequest("use /essay for essay questions");
        };

        // Atomic increment in the same transaction; no read-modify-write.
        if (result.correct()) {
            stats.recordCorrectAttempt(questionId);
        } else {
            stats.recordWrongAttempt(questionId);
        }
        return result;
    }

    private AnswerResult gradeChoice(Question q, AnswerRequest request) {
        String choiceId = request == null ? null : request.choiceId();
        if (choiceId == null || choiceId.isBlank()) {
            throw badRequest("choiceId is required");
        }
        List<Choice> choices = q.getChoices() == null ? List.of() : q.getChoices();
        if (choices.stream().noneMatch(c -> c.id().equals(choiceId))) {
            throw badRequest("unknown choiceId");
        }
        boolean correct = choiceId.equals(q.getCorrectChoice());
        return new AnswerResult(correct, q.getExplanation(), q.getCorrectChoice(), null);
    }

    private AnswerResult gradeShort(Question q, AnswerRequest request) {
        String text = request == null ? null : request.text();
        if (text == null || text.isBlank()) {
            throw badRequest("text is required");
        }
        if (text.length() > MAX_TEXT_LENGTH) {
            throw badRequest("text must be at most " + MAX_TEXT_LENGTH + " characters");
        }
        List<String> accepted = q.getAcceptedAnswers() == null ? List.of() : q.getAcceptedAnswers();
        String submitted = AnswerNormalizer.normalize(text);
        boolean correct = accepted.stream().anyMatch(a -> AnswerNormalizer.normalize(a).equals(submitted));
        return new AnswerResult(correct, q.getExplanation(), null, accepted);
    }

    private static ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "bad_request", message);
    }
}
