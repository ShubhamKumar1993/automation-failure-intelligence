package failureintelligence;

import java.util.List;

public class AIAnalysisInput {

    private FailureSummary summary;
    private List<FailureLog> failures;

    public FailureSummary getSummary() {
        return summary;
    }

    public void setSummary(FailureSummary summary) {
        this.summary = summary;
    }

    public List<FailureLog> getFailures() {
        return failures;
    }

    public void setFailures(List<FailureLog> failures) {
        this.failures = failures;
    }
}