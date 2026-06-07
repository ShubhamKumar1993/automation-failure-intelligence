package failureintelligence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class FailureSummaryGenerator {

    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void generateSummary() {

        try {
            String folderPath = System.getProperty(
                    "failure.logs.path",
                    System.getProperty("user.dir") + "/target/FailureLogs"
            );

            File folder = new File(folderPath);

            if (!folder.exists() || folder.listFiles() == null) {
                return;
            }

            Map<String, Integer> exceptionCount = new HashMap<>();
            Map<String, Integer> categoryCount = new HashMap<>();

            int totalFailures = 0;

            for (File file : folder.listFiles()) {

                if (file.isFile() && file.getName().endsWith(".json")) {

                    FailureLog failureLog = mapper.readValue(file, FailureLog.class);

                    totalFailures++;

                    exceptionCount.put(
                            failureLog.getExceptionType(),
                            exceptionCount.getOrDefault(failureLog.getExceptionType(), 0) + 1
                    );

                    categoryCount.put(
                            failureLog.getCategory(),
                            categoryCount.getOrDefault(failureLog.getCategory(), 0) + 1
                    );
                }
            }

            FailureSummary summary = new FailureSummary();

            summary.setTotalFailures(totalFailures);
            summary.setExceptionCount(exceptionCount);
            summary.setCategoryCount(categoryCount);

            File summaryFile = new File(folderPath + "/failure-summary.json");

            mapper.writeValue(summaryFile, summary);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}