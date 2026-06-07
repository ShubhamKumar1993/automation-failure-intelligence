package failureintelligence;

import java.util.Map;

public class FailureSummary {

    private int totalFailures;
    private Map<String, Integer> exceptionCount;
    private Map<String, Integer> categoryCount;

    public int getTotalFailures() {
        return totalFailures;
    }

    public void setTotalFailures(int totalFailures) {
        this.totalFailures = totalFailures;
    }

    public Map<String, Integer> getExceptionCount() {
        return exceptionCount;
    }

    public void setExceptionCount(Map<String, Integer> exceptionCount) {
        this.exceptionCount = exceptionCount;
    }

    public Map<String, Integer> getCategoryCount() {
        return categoryCount;
    }

    public void setCategoryCount(Map<String, Integer> categoryCount) {
        this.categoryCount = categoryCount;
    }
}