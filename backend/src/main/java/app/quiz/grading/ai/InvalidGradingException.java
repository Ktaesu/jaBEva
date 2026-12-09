package app.quiz.grading.ai;

/** The model's response was not a valid grading for the rubric. */
public class InvalidGradingException extends RuntimeException {

    public InvalidGradingException(String message) {
        super(message);
    }

    public InvalidGradingException(String message, Throwable cause) {
        super(message, cause);
    }
}
