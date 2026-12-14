package app.quiz.grading;

import app.quiz.api.ApiExceptionHandler.ApiException;
import app.quiz.api.Dtos.EssayMode;
import app.quiz.api.Dtos.EssayRequest;
import app.quiz.api.Dtos.EssayResult;
import app.quiz.api.Dtos.RubricItemResult;
import app.quiz.content.ContentModel.QType;
import app.quiz.content.ContentModel.RubricItem;
import app.quiz.domain.Question;
import app.quiz.domain.QuestionRepository;
import app.quiz.domain.QuestionStatRepository;
import app.quiz.grading.GradingStats.Outcome;
import app.quiz.grading.ai.EssayPromptBuilder;
import app.quiz.grading.ai.EssayResponseParser;
import app.quiz.grading.ai.GradingProvider;
import app.quiz.grading.ai.GradingProviderException;
import app.quiz.grading.ai.GradingProviderException.Reason;
import app.quiz.grading.ai.GradingQuota;
import app.quiz.grading.ai.InvalidGradingException;
import app.quiz.grading.ai.ItemScore;
import app.quiz.grading.ai.Prompt;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Grades essay answers with the AI provider, falling back to self-grading data on any failure.
 * Deliberately not transactional as a whole: the external call must not hold a DB connection.
 * The answer text is never stored or logged.
 */
@Service
public class EssayGradingService {

    private final QuestionRepository questions;
    private final QuestionStatRepository stats;
    private final ObjectProvider<GradingProvider> provider;
    private final EssayPromptBuilder promptBuilder;
    private final EssayResponseParser parser;
    private final GradingQuota quota;
    private final GradingProperties props;
    private final TransactionTemplate tx;
    private final GradingStats gradingStats;

    public EssayGradingService(QuestionRepository questions, QuestionStatRepository stats,
                               ObjectProvider<GradingProvider> provider, EssayPromptBuilder promptBuilder,
                               EssayResponseParser parser, GradingQuota quota, GradingProperties props,
                               TransactionTemplate tx, GradingStats grading) {
        this.questions = questions;
        this.stats = stats;
        this.provider = provider;
        this.promptBuilder = promptBuilder;
        this.parser = parser;
        this.quota = quota;
        this.props = props;
        this.tx = tx;
        this.gradingStats = grading;
    }

    public EssayResult grade(String questionId, EssayRequest request, String clientIp) {
        Question q = questions.findById(questionId)
                .filter(Question::isActive)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found",
                        "question not found: " + questionId));
        if (q.getType() != QType.ESSAY) {
            throw badRequest("not an essay question");
        }
        if (request == null || request.mode() == null) {
            throw badRequest("mode is required");
        }
        String text = request.text();
        if (text == null || text.isBlank()) {
            throw badRequest("text is required");
        }
        if (text.length() > props.maxAnswerLength()) {
            throw badRequest("text must be at most " + props.maxAnswerLength() + " characters");
        }

        if (request.mode() == EssayMode.SELF) {
            gradingStats.record(Outcome.SELF);
            return selfResult(q, null);
        }

        GradingProvider ai = provider.getIfAvailable();
        if (ai == null) {
            gradingStats.record(Outcome.UNAVAILABLE);
            return selfResult(q, "unavailable");
        }
        if (!quota.tryAcquire(clientIp)) {
            gradingStats.record(Outcome.QUOTA);
            return selfResult(q, "quota");
        }

        List<ItemScore> scores;
        try {
            Prompt prompt = promptBuilder.build(q, text);
            scores = parser.parse(ai.generate(prompt.system(), prompt.user()), q.getRubric());
        } catch (GradingProviderException e) {
            boolean timeout = e.reason() == Reason.TIMEOUT;
            gradingStats.record(timeout ? Outcome.TIMEOUT : Outcome.ERROR);
            return selfResult(q, timeout ? "timeout" : "error");
        } catch (InvalidGradingException e) {
            gradingStats.record(Outcome.INVALID);
            return selfResult(q, "invalid");
        } catch (RuntimeException e) {
            gradingStats.record(Outcome.ERROR);
            return selfResult(q, "error");
        }
        gradingStats.record(Outcome.AI);
        return aiResult(q, scores);
    }

    private EssayResult aiResult(Question q, List<ItemScore> scores) {
        List<RubricItem> rubric = q.getRubric();
        List<RubricItemResult> items = new ArrayList<>(rubric.size());
        int total = 0;
        for (int i = 0; i < rubric.size(); i++) {
            ItemScore s = scores.get(i);
            total += s.score();
            items.add(new RubricItemResult(rubric.get(i).point(), rubric.get(i).weight(), s.score(), s.comment()));
        }
        boolean correct = total >= props.passScore();
        tx.executeWithoutResult(status -> {
            if (correct) {
                stats.recordCorrectAttempt(q.getId());
            } else {
                stats.recordWrongAttempt(q.getId());
            }
        });
        return new EssayResult(EssayMode.AI, null, total, correct, props.passScore(), items, q.getModelAnswer(),
                q.getExplanation());
    }

    private EssayResult selfResult(Question q, String fallbackReason) {
        List<RubricItemResult> items = q.getRubric().stream()
                .map(r -> new RubricItemResult(r.point(), r.weight(), null, null))
                .toList();
        return new EssayResult(EssayMode.SELF, fallbackReason, null, null, props.passScore(), items,
                q.getModelAnswer(), q.getExplanation());
    }

    private static ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "bad_request", message);
    }
}
