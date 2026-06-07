package failureintelligence;

public class AIRecommendation {

    private String category;
    private String rootCause;
    private String suggestedFix;
    private double confidence;
    private boolean autoFixSafe;
    private String riskLevel;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getRootCause() {
        return rootCause;
    }

    public void setRootCause(String rootCause) {
        this.rootCause = rootCause;
    }

    public String getSuggestedFix() {
        return suggestedFix;
    }

    public void setSuggestedFix(String suggestedFix) {
        this.suggestedFix = suggestedFix;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public boolean isAutoFixSafe() {
        return autoFixSafe;
    }

    public void setAutoFixSafe(boolean autoFixSafe) {
        this.autoFixSafe = autoFixSafe;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }
}