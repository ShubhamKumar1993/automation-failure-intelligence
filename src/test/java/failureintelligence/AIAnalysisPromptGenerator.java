package failureintelligence;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileWriter;

public class AIAnalysisPromptGenerator {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static void generatePrompt() {

        try {
            String folderPath = System.getProperty(
                    "failure.logs.path",
                    System.getProperty("user.dir") + "/target/FailureLogs"
            );

            File inputFile = new File(folderPath + "/ai-analysis-input.json");

            AIAnalysisInput input = mapper.readValue(
                    inputFile,
                    AIAnalysisInput.class
            );

            String prompt = buildPrompt(input);

            File promptFile = new File(folderPath + "/ai-analysis-prompt.txt");

            try (FileWriter writer = new FileWriter(promptFile)) {
                writer.write(prompt);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String buildPrompt(AIAnalysisInput input) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("You are an expert Selenium/Appium automation failure analyzer.\n\n");

        prompt.append("Analyze the following automation failure data.\n\n");

        prompt.append("Return response ONLY in valid JSON format.\n\n");

        prompt.append("Required JSON format:\n");
        prompt.append("{\n");
        prompt.append("  \"overallRootCause\": \"\",\n");
        prompt.append("  \"topExceptionType\": \"\",\n");
        prompt.append("  \"topCategory\": \"\",\n");
        prompt.append("  \"recommendations\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"category\": \"\",\n");
        prompt.append("      \"rootCause\": \"\",\n");
        prompt.append("      \"suggestedFix\": \"\",\n");
        prompt.append("      \"confidence\": 0.0,\n");
        prompt.append("      \"autoFixSafe\": false,\n");
        prompt.append("      \"riskLevel\": \"LOW/MEDIUM/HIGH\"\n");
        prompt.append("    }\n");
        prompt.append("  ]\n");
        prompt.append("}\n\n");

        prompt.append("Failure Summary:\n");
        prompt.append("Total Failures: ")
                .append(input.getSummary().getTotalFailures())
                .append("\n");

        prompt.append("Exception Count: ")
                .append(input.getSummary().getExceptionCount())
                .append("\n");

        prompt.append("Category Count: ")
                .append(input.getSummary().getCategoryCount())
                .append("\n\n");

        prompt.append("Detailed Failures:\n");

        for (FailureLog failure : input.getFailures()) {

            prompt.append("\n--- Failure ---\n");
            prompt.append("Test Name: ").append(failure.getTestName()).append("\n");
            prompt.append("Class Name: ").append(failure.getClassName()).append("\n");
            prompt.append("Method Name: ").append(failure.getMethodName()).append("\n");
            prompt.append("Exception Type: ").append(failure.getExceptionType()).append("\n");
            prompt.append("Exception Message: ").append(failure.getExceptionMessage()).append("\n");
            prompt.append("Category: ").append(failure.getCategory()).append("\n");
            prompt.append("Rule Confidence: ").append(failure.getConfidence()).append("\n");
            prompt.append("Stack Trace: ").append(trimStackTrace(failure.getStackTrace())).append("\n");
        }

        return prompt.toString();
    }

    private static String trimStackTrace(String stackTrace) {

        if (stackTrace == null) {
            return "";
        }

        int maxLength = 1000;

        if (stackTrace.length() > maxLength) {
            return stackTrace.substring(0, maxLength);
        }

        return stackTrace;
    }
}