package failureintelligence;

public class AutoFixResult {

    private boolean fixAvailable;
    private String fixContent;

    public AutoFixResult(boolean fixAvailable, String fixContent) {
        this.fixAvailable = fixAvailable;
        this.fixContent = fixContent;
    }

    public boolean isFixAvailable() {
        return fixAvailable;
    }

    public String getFixContent() {
        return fixContent;
    }
}
