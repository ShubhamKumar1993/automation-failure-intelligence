package failureintelligence;

public class FailureAnalysisModel {

    private String testName;
    private String className;
    private String methodName;
    private String exceptionType;
    private String errorMessage;
    private String locator;
    private String filePath;
    private String category;
    private String rootCause;
    private String suggestedFix;
    private double confidenceScore;
    private boolean autoFixAllowed;

    public FailureAnalysisModel() {
    }

    public FailureAnalysisModel(String testName,
                                String className,
                                String methodName,
                                String exceptionType,
                                String errorMessage,
                                String locator,
                                String filePath,
                                String category,
                                String rootCause,
                                String suggestedFix,
                                double confidenceScore,
                                boolean autoFixAllowed) {
        this.testName = testName;
        this.className = className;
        this.methodName = methodName;
        this.exceptionType = exceptionType;
        this.errorMessage = errorMessage;
        this.locator = locator;
        this.filePath = filePath;
        this.category = category;
        this.rootCause = rootCause;
        this.suggestedFix = suggestedFix;
        this.confidenceScore = confidenceScore;
        this.autoFixAllowed = autoFixAllowed;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public String getExceptionType() {
        return exceptionType;
    }

    public void setExceptionType(String exceptionType) {
        this.exceptionType = exceptionType;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getLocator() {
        return locator;
    }

    public void setLocator(String locator) {
        this.locator = locator;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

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

    public double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public boolean isAutoFixAllowed() {
        return autoFixAllowed;
    }

    public void setAutoFixAllowed(boolean autoFixAllowed) {
        this.autoFixAllowed = autoFixAllowed;
    }

    @Override
    public String toString() {
        return "FailureAnalysisModel{" +
                "testName='" + testName + '\'' +
                ", className='" + className + '\'' +
                ", methodName='" + methodName + '\'' +
                ", exceptionType='" + exceptionType + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                ", locator='" + locator + '\'' +
                ", filePath='" + filePath + '\'' +
                ", category='" + category + '\'' +
                ", rootCause='" + rootCause + '\'' +
                ", suggestedFix='" + suggestedFix + '\'' +
                ", confidenceScore=" + confidenceScore +
                ", autoFixAllowed=" + autoFixAllowed +
                '}';
    }
}
