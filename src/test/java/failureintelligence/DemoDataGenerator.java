package failureintelligence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DemoDataGenerator {

    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void generateDemoHistory() {

        try {
            File historyBaseFolder = new File(
                    System.getProperty("user.dir") + "/failure-history"
            );

            if (!historyBaseFolder.exists()) {
                historyBaseFolder.mkdirs();
            }

            createDemoRun("2026-06-01_10-15-00", 4);
            createDemoRun("2026-06-02_11-20-00", 6);
            createDemoRun("2026-06-03_12-10-00", 3);
            createDemoRun("2026-06-04_15-45-00", 8);
            createDemoRun("2026-06-05_18-30-00", 5);
            createDemoRun("2026-06-06_09-30-00", 7);
            createDemoRun("2026-06-07_14-10-00", 4);

            System.out.println("Demo historical data generated.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void createDemoRun(String runFolderName, int failureCount) throws Exception {

        File runFolder = new File(
                System.getProperty("user.dir")
                        + "/failure-history/"
                        + runFolderName
        );

        if (!runFolder.exists()) {
            runFolder.mkdirs();
        }

        Map<String, Integer> exceptionCount = new LinkedHashMap<>();
        Map<String, Integer> categoryCount = new LinkedHashMap<>();

        for (int i = 1; i <= failureCount; i++) {

            FailureLog log = createFailure(i, runFolderName);

            mapper.writeValue(
                    new File(runFolder, "demoFailure_" + i + ".json"),
                    log
            );

            exceptionCount.put(
                    log.getExceptionType(),
                    exceptionCount.getOrDefault(log.getExceptionType(), 0) + 1
            );

            categoryCount.put(
                    log.getCategory(),
                    categoryCount.getOrDefault(log.getCategory(), 0) + 1
            );
        }

        FailureSummary summary = new FailureSummary();
        summary.setTotalFailures(failureCount);
        summary.setExceptionCount(exceptionCount);
        summary.setCategoryCount(categoryCount);

        mapper.writeValue(
                new File(runFolder, "failure-summary.json"),
                summary
        );
    }

    private static FailureLog createFailure(int index, String runFolderName) {

        List<String[]> samples = List.of(
                new String[]{"TimeoutException", "SYNCHRONIZATION_ISSUE", "AddToCartTest", "addProductToCart"},
                new String[]{"NoSuchElementException", "LOCATOR_ISSUE", "LoginTest", "verifyLogin"},
                new String[]{"StaleElementReferenceException", "DOM_REFRESH_ISSUE", "CheckoutTest", "placeOrder"},
                new String[]{"AssertionError", "ASSERTION_OR_TEST_DATA_ISSUE", "PaymentTest", "verifyPaymentTotal"},
                new String[]{"ElementClickInterceptedException", "CLICK_INTERCEPTION_ISSUE", "BasketTest", "goToBasket"}
        );

        String[] sample = samples.get(index % samples.size());

        FailureLog log = new FailureLog();

        log.setTestName(sample[2]);
        log.setClassName("demo.tests." + sample[2]);
        log.setMethodName(sample[3]);
        log.setExceptionType(sample[0]);
        log.setExceptionMessage("Demo failure generated for dashboard presentation.");
        log.setStackTrace("Demo stack trace for " + sample[0]);
        log.setCategory(sample[1]);
        log.setConfidence(0.90);
        log.setClassificationSource("DEMO_RULE_ENGINE");
        log.setBrowser("chrome");
        log.setEnvironment("stage");
        log.setReportPath("demo-report.html");
        log.setScreenshotPath("demo-screenshot.png");
        log.setTimestamp(runFolderName);

        return log;
    }
}