package failureintelligence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;

public class MasterDashboardDataGenerator {

    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);
    private static int countFailures(File runFolder) {

        File[] files = runFolder.listFiles();

        if (files == null) {
            return 0;
        }

        int count = 0;

        for (File file : files) {

            if (file.isFile()
                    && file.getName().endsWith(".json")
                    && !file.getName().equals("failure-summary.json")
                    && !file.getName().equals("dashboard-data.json")
                    && !file.getName().equals("ai-analysis-input.json")
                    && !file.getName().equals("ai-analysis-output.json")) {

                count++;
            }
        }

        return count;
    }
    private static String formatRunDate(String folderName) {

        try {
            java.time.LocalDateTime dateTime =
                    java.time.LocalDateTime.parse(
                            folderName,
                            java.time.format.DateTimeFormatter
                                    .ofPattern("yyyy-MM-dd_HH-mm-ss")
                    );

            return dateTime.format(
                    java.time.format.DateTimeFormatter.ofPattern("dd MMM yy")
            );

        } catch (Exception e) {
            return folderName;
        }
    }

    public static void generateMasterDashboardData() {

        try {
            String currentRunFolderPath = System.getProperty(
                    "failure.logs.path",
                    System.getProperty("user.dir") + "/target/FailureLogs"
            );

            File currentRunFolder = new File(currentRunFolderPath);

            File historyBaseFolder = new File(
                    System.getProperty("user.dir") + "/failure-history"
            );

            if (!historyBaseFolder.exists()) {
                historyBaseFolder.mkdirs();
            }

            File historyRunFolder = new File(
                    historyBaseFolder,
                    currentRunFolder.getName()
            );

            if (!historyRunFolder.exists()) {
                historyRunFolder.mkdirs();
            }

            copyCurrentRunToHistory(currentRunFolder, historyRunFolder);

            File[] runFolders = historyBaseFolder.listFiles(File::isDirectory);

            if (runFolders == null) {
                return;
            }

            Arrays.sort(runFolders, Comparator.comparing(File::getName));

            List<Map<String, Object>> historicalTrend = new ArrayList<>();
            Map<String, Integer> overallExceptionCount = new LinkedHashMap<>();
            Map<String, Integer> overallCategoryCount = new LinkedHashMap<>();
            Map<String, Integer> repeatedTestCount = new LinkedHashMap<>();

            int totalRuns = 0;
            int totalFailures = 0;
            Map<String, Integer> dateWiseFailureCount = new LinkedHashMap<>();
            for (File runFolder : runFolders) {

                File summaryFile = new File(runFolder, "failure-summary.json");

                if (!summaryFile.exists()) {
                    continue;
                }
                totalRuns++;

                int runFailureCount = countFailures(runFolder);

                totalFailures += runFailureCount;

                String runDate = formatRunDate(runFolder.getName());

                dateWiseFailureCount.put(
                        runDate,
                        dateWiseFailureCount.getOrDefault(runDate, 0) + runFailureCount
                );

                FailureSummary summary = mapper.readValue(
                        summaryFile,
                        FailureSummary.class
                );

                mergeCounts(
                        overallExceptionCount,
                        summary.getExceptionCount()
                );

                mergeCounts(
                        overallCategoryCount,
                        summary.getCategoryCount()
                );

                collectRepeatedTests(runFolder, repeatedTestCount);
            }

            for (Map.Entry<String, Integer> entry : dateWiseFailureCount.entrySet()) {

                Map<String, Object> trendPoint = new LinkedHashMap<>();

                trendPoint.put("runName", entry.getKey());
                trendPoint.put("totalFailures", entry.getValue());

                historicalTrend.add(trendPoint);
            }
            Map<String, Object> masterData = new LinkedHashMap<>();
            masterData.put("totalRuns", totalRuns);
            masterData.put("totalFailures", totalFailures);
            masterData.put("uniqueExceptionTypes", overallExceptionCount.size());
            masterData.put("historicalTrend", historicalTrend);
            masterData.put("overallExceptionCount", overallExceptionCount);
            masterData.put("overallCategoryCount", overallCategoryCount);
            masterData.put("repeatedTests", toSortedRepeatedTests(repeatedTestCount));

            mapper.writeValue(
                    new File(historyBaseFolder, "master-dashboard-data.json"),
                    masterData
            );

            System.out.println("master-dashboard-data.json generated in failure-history");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void copyCurrentRunToHistory(
            File currentRunFolder,
            File historyRunFolder
    ) throws Exception {

        File[] files = currentRunFolder.listFiles();

        if (files == null) {
            return;
        }

        for (File file : files) {

            if (file.isFile() && file.getName().endsWith(".json")) {

                Files.copy(
                        file.toPath(),
                        new File(historyRunFolder, file.getName()).toPath(),
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        }
    }

    private static void mergeCounts(
            Map<String, Integer> target,
            Map<String, Integer> source
    ) {
        if (source == null) {
            return;
        }

        for (Map.Entry<String, Integer> entry : source.entrySet()) {
            target.put(
                    entry.getKey(),
                    target.getOrDefault(entry.getKey(), 0) + entry.getValue()
            );
        }
    }

    private static void collectRepeatedTests(
            File runFolder,
            Map<String, Integer> repeatedTestCount
    ) {

        File[] files = runFolder.listFiles();

        if (files == null) {
            return;
        }

        for (File file : files) {

            if (file.isFile()
                    && file.getName().endsWith(".json")
                    && !file.getName().equals("failure-summary.json")
                    && !file.getName().equals("ai-analysis-input.json")
                    && !file.getName().equals("ai-analysis-output.json")
                    && !file.getName().equals("dashboard-data.json")) {

                try {
                    FailureLog log = mapper.readValue(file, FailureLog.class);

                    String testName = log.getTestName();

                    if (testName == null || testName.isBlank()) {
                        testName = log.getMethodName();
                    }

                    if (testName == null || testName.isBlank()) {
                        testName = "UNKNOWN_TEST";
                    }

                    repeatedTestCount.put(
                            testName,
                            repeatedTestCount.getOrDefault(testName, 0) + 1
                    );

                } catch (Exception ignored) {
                }
            }
        }
    }

    private static List<Map<String, Object>> toSortedRepeatedTests(
            Map<String, Integer> repeatedTestCount
    ) {

        List<Map<String, Object>> repeatedTests = new ArrayList<>();

        repeatedTestCount.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(entry -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("testName", entry.getKey());
                    row.put("failureCount", entry.getValue());
                    repeatedTests.add(row);
                });

        return repeatedTests;
    }
}