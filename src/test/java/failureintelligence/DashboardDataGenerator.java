package failureintelligence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.util.*;

public class DashboardDataGenerator {

    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private static String formatRunDate(String folderName) {

        try {
            java.time.LocalDateTime dateTime =
                    java.time.LocalDateTime.parse(
                            folderName,
                            java.time.format.DateTimeFormatter
                                    .ofPattern("yyyy-MM-dd_HH-mm-ss")
                    );

            return dateTime.format(
                    java.time.format.DateTimeFormatter
                            .ofPattern("dd MMM yy")
            );

        } catch (Exception e) {
            return folderName;
        }
    }
    private static List<Map<String, Object>> buildSimpleHistoricalTrend() {

        List<Map<String, Object>> trend = new ArrayList<>();

        try {
            File historyFolder = new File(
                    System.getProperty("user.dir") + "/failure-history"
            );

            File[] runFolders = historyFolder.listFiles(File::isDirectory);

            if (runFolders == null) {
                return trend;
            }

            Arrays.sort(runFolders, Comparator.comparing(File::getName));

            Map<String, Integer> dateWiseCount = new LinkedHashMap<>();

            for (File runFolder : runFolders) {

                File summaryFile = new File(runFolder, "failure-summary.json");

                if (!summaryFile.exists()) {
                    continue;
                }

                FailureSummary summary = mapper.readValue(
                        summaryFile,
                        FailureSummary.class
                );

                String date = formatRunDate(runFolder.getName());

                dateWiseCount.put(
                        date,
                        dateWiseCount.getOrDefault(date, 0)
                                + summary.getTotalFailures()
                );
            }

            for (Map.Entry<String, Integer> entry : dateWiseCount.entrySet()) {

                Map<String, Object> point = new LinkedHashMap<>();

                point.put("runName", entry.getKey());
                point.put("totalFailures", entry.getValue());

                trend.add(point);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return trend;
    }
    public static void generateDashboardData() {

        try {
            String currentRunFolderPath = System.getProperty(
                    "failure.logs.path",
                    System.getProperty("user.dir") + "/target/FailureLogs"
            );

            File currentRunFolder = new File(currentRunFolderPath);

            FailureSummary summary = mapper.readValue(
                    new File(currentRunFolderPath + "/failure-summary.json"),
                    FailureSummary.class
            );

            Map<String, Object> data = new LinkedHashMap<>();

            data.put("summary", summary);
            data.put("topFailedTests", readFailureLogs(currentRunFolder));
            data.put("historicalTrend", buildSimpleHistoricalTrend());

            File aiFile = new File(currentRunFolderPath + "/ai-analysis-output.json");

            if (aiFile.exists()) {
                data.put("aiAnalysis", mapper.readTree(aiFile));
            } else {
                data.put("aiAnalysis", Map.of("message", "AI analysis not available"));
            }

            mapper.writeValue(
                    new File(currentRunFolderPath + "/dashboard-data.json"),
                    data
            );

            System.out.println("dashboard-data.json generated");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static List<Map<String, Object>> readFailureLogs(File folder) throws Exception {

        List<Map<String, Object>> failedTests = new ArrayList<>();

        File[] files = folder.listFiles();

        if (files == null) {
            return failedTests;
        }

        for (File file : files) {

            if (file.isFile()
                    && file.getName().endsWith(".json")
                    && !file.getName().equals("failure-summary.json")
                    && !file.getName().equals("ai-analysis-input.json")
                    && !file.getName().equals("ai-analysis-output.json")
                    && !file.getName().equals("dashboard-data.json")) {

                FailureLog failureLog = mapper.readValue(file, FailureLog.class);

                Map<String, Object> row = new LinkedHashMap<>();

                row.put("testName", failureLog.getTestName());
                row.put("className", failureLog.getClassName());
                row.put("methodName", failureLog.getMethodName());
                row.put("exceptionType", failureLog.getExceptionType());
                row.put("category", failureLog.getCategory());
                row.put("confidence", failureLog.getConfidence());
                row.put("timestamp", failureLog.getTimestamp());

                failedTests.add(row);
            }
        }

        return failedTests;
    }

    private static List<Map<String, Object>> buildHistoricalTrend() {

        List<Map<String, Object>> trend = new ArrayList<>();

        try {
            File baseFolder = new File(
                    System.getProperty("user.dir") + "/target/FailureLogs"
            );

            File[] runFolders = baseFolder.listFiles(File::isDirectory);

            if (runFolders == null) {
                return trend;
            }

            Arrays.sort(runFolders, Comparator.comparing(File::getName));

            for (File runFolder : runFolders) {

                File summaryFile = new File(runFolder, "failure-summary.json");

                if (summaryFile.exists()) {

                    FailureSummary runSummary = mapper.readValue(
                            summaryFile,
                            FailureSummary.class
                    );

                    Map<String, Object> point = new LinkedHashMap<>();

                    point.put("runName", runFolder.getName());
                    point.put("totalFailures", runSummary.getTotalFailures());
                    point.put("exceptionCount", runSummary.getExceptionCount());
                    point.put("categoryCount", runSummary.getCategoryCount());

                    trend.add(point);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return trend;
    }
}