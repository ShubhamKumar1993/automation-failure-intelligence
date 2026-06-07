package failureintelligence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AIAnalysisInputGenerator {

    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void generateAIInput() {

        try {
            String folderPath = System.getProperty(
                    "failure.logs.path",
                    System.getProperty("user.dir") + "/target/FailureLogs"
            );

            File folder = new File(folderPath);

            if (!folder.exists() || folder.listFiles() == null) {
                return;
            }

            File summaryFile = new File(folderPath + "/failure-summary.json");

            if (!summaryFile.exists()) {
                System.out.println("failure-summary.json not found");
                return;
            }

            FailureSummary summary = mapper.readValue(
                    summaryFile,
                    FailureSummary.class
            );

            List<FailureLog> failures = new ArrayList<>();

            for (File file : folder.listFiles()) {

                if (file.isFile()
                        && file.getName().endsWith(".json")
                        && !file.getName().equals("failure-summary.json")
                        && !file.getName().equals("ai-analysis-input.json")) {

                    FailureLog failureLog = mapper.readValue(
                            file,
                            FailureLog.class
                    );

                    failures.add(failureLog);
                }
            }

            AIAnalysisInput input = new AIAnalysisInput();
            input.setSummary(summary);
            input.setFailures(failures);

            File outputFile = new File(folderPath + "/ai-analysis-input.json");

            mapper.writeValue(outputFile, input);

            System.out.println("AI input generated: " + outputFile.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}