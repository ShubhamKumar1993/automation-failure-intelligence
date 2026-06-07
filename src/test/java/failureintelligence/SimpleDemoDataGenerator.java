package failureintelligence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SimpleDemoDataGenerator {

    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void generateSimpleDemoData() {

        try {
            String folderPath = System.getProperty(
                    "failure.logs.path",
                    System.getProperty("user.dir") + "/target/FailureLogs"
            );

            File folder = new File(folderPath);

            if (!folder.exists()) {
                folder.mkdirs();
            }

            List<FailureLog> demoFailures = List.of(
                    createFailure("LoginTest", "verifyLogin", "NoSuchElementException", "LOCATOR_ISSUE"),
                    createFailure("CartTest", "addToCart", "TimeoutException", "SYNCHRONIZATION_ISSUE"),
                    createFailure("CheckoutTest", "placeOrder", "StaleElementReferenceException", "DOM_REFRESH_ISSUE"),
                    createFailure("PaymentTest", "payNow", "ElementClickInterceptedException", "CLICK_INTERCEPTION_ISSUE"),
                    createFailure("SearchTest", "searchProduct", "ElementNotInteractableException", "ELEMENT_NOT_READY"),
                    createFailure("BrowserTest", "launchBrowser", "SessionNotCreatedException", "BROWSER_DRIVER_COMPATIBILITY"),
                    createFailure("ApiTest", "verifyStatusCode", "AssertionError", "ASSERTION_OR_TEST_DATA_ISSUE"),
                    createFailure("GridTest", "startSession", "WebDriverException", "WEBDRIVER_GENERAL_ISSUE")
            );

            Map<String, Integer> exceptionCount = new LinkedHashMap<>();
            Map<String, Integer> categoryCount = new LinkedHashMap<>();

            int index = 1;

            for (FailureLog failure : demoFailures) {

                mapper.writeValue(
                        new File(folder, "demo_simple_failure_" + index + ".json"),
                        failure
                );

                exceptionCount.put(
                        failure.getExceptionType(),
                        exceptionCount.getOrDefault(failure.getExceptionType(), 0) + 1
                );

                categoryCount.put(
                        failure.getCategory(),
                        categoryCount.getOrDefault(failure.getCategory(), 0) + 1
                );

                index++;
            }

            FailureSummary summary = new FailureSummary();
            summary.setTotalFailures(demoFailures.size());
            summary.setExceptionCount(exceptionCount);
            summary.setCategoryCount(categoryCount);

            mapper.writeValue(
                    new File(folder, "failure-summary.json"),
                    summary
            );

            mapper.writeValue(
                    new File(folder, "ai-analysis-output.json"),
                    createAIResponse()
            );

            System.out.println("Simple dashboard demo data generated.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static FailureLog createFailure(
            String testName,
            String methodName,
            String exceptionType,
            String category
    ) {
        FailureLog log = new FailureLog();

        log.setTestName(testName);
        log.setClassName("demo.tests." + testName);
        log.setMethodName(methodName);
        log.setExceptionType(exceptionType);
        log.setExceptionMessage("Demo " + exceptionType + " generated for dashboard presentation.");
        log.setStackTrace("Demo stack trace for " + exceptionType);
        log.setCategory(category);
        log.setConfidence(0.90);
        log.setClassificationSource("DEMO_RULE_ENGINE");
        log.setBrowser("chrome");
        log.setEnvironment("stage");
        log.setReportPath("demo-extent-report.html");
        log.setScreenshotPath("demo-screenshot.png");
        log.setTimestamp(java.time.LocalDateTime.now().toString());

        return log;
    }

    private static Map<String, Object> createAIResponse() {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("overallRootCause",
                "Demo analysis shows mixed automation failures caused by locator issues, synchronization gaps, DOM refresh, browser compatibility, and assertion mismatches.");

        response.put("topExceptionType", "TimeoutException");
        response.put("topCategory", "SYNCHRONIZATION_ISSUE");

        response.put("recommendations", List.of(
                recommendation(
                        "LOCATOR_ISSUE",
                        "Locator is either changed, dynamic, or not available on page.",
                        "Use stable locators like data-testid or improve XPath/CSS strategy.",
                        0.91,
                        true,
                        "LOW"
                ),
                recommendation(
                        "SYNCHRONIZATION_ISSUE",
                        "Element is not ready before action is performed.",
                        "Use explicit wait with ExpectedConditions.elementToBeClickable or visibilityOfElementLocated.",
                        0.94,
                        true,
                        "LOW"
                ),
                recommendation(
                        "DOM_REFRESH_ISSUE",
                        "Element reference became stale after DOM update.",
                        "Re-locate element before performing action and avoid storing WebElement for long duration.",
                        0.89,
                        true,
                        "MEDIUM"
                ),
                recommendation(
                        "CLICK_INTERCEPTION_ISSUE",
                        "Another element like popup, loader, or overlay is blocking the click.",
                        "Wait for overlay to disappear before clicking or scroll element into view.",
                        0.86,
                        true,
                        "MEDIUM"
                ),
                recommendation(
                        "BROWSER_DRIVER_COMPATIBILITY",
                        "Browser and driver versions are incompatible.",
                        "Use WebDriverManager or update browser/driver versions in Jenkins agents.",
                        0.92,
                        false,
                        "HIGH"
                )
        ));

        return response;
    }

    private static Map<String, Object> recommendation(
            String category,
            String rootCause,
            String suggestedFix,
            double confidence,
            boolean autoFixSafe,
            String riskLevel
    ) {
        Map<String, Object> rec = new LinkedHashMap<>();

        rec.put("category", category);
        rec.put("rootCause", rootCause);
        rec.put("suggestedFix", suggestedFix);
        rec.put("confidence", confidence);
        rec.put("autoFixSafe", autoFixSafe);
        rec.put("riskLevel", riskLevel);

        return rec;
    }
}