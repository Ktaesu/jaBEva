package app.quiz.grading.ai;

public class GradingProviderException extends RuntimeException {

    public enum Reason { TIMEOUT, ERROR }

    private final Reason reason;

    public GradingProviderException(Reason reason) {
        this(reason, null);
    }

    public GradingProviderException(Reason reason, Throwable cause) {
        super("grading provider failed: " + reason, cause);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
