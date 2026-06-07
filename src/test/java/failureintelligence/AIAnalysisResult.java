package failureintelligence;

import java.util.List;

public class AIAnalysisResult {

    private String overallRootCause;
    private String topExceptionType;
    private String topCategory;
    private List<AIRecommendation> recommendations;

    public String getOverallRootCause() {
        return overallRootCause;
    }

    public void setOverallRootCause(String overallRootCause) {
        this.overallRootCause = overallRootCause;
    }

    public String getTopExceptionType() {
        return topExceptionType;
    }

    public void setTopExceptionType(String topExceptionType) {
        this.topExceptionType = topExceptionType;
    }

    public String getTopCategory() {
        return topCategory;
    }

    public void setTopCategory(String topCategory) {
        this.topCategory = topCategory;
    }

    public List<AIRecommendation> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<AIRecommendation> recommendations) {
        this.recommendations = recommendations;
    }
}