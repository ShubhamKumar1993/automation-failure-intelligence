package failureintelligence;
import org.testng.ITestResult;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

public class FailureCollector {

    public static void collectFailure(
            ITestResult result,
            String browser,
            String environment,
            String reportPath,
            String screenshotPath
    ) {

        Throwable throwable = result.getThrowable();

        FailureLog failureLog = new FailureLog();

        failureLog.setTestName(result.getTestName());
        failureLog.setClassName(result.getTestClass().getName());
        failureLog.setMethodName(result.getMethod().getMethodName());

        if (throwable != null) {
            failureLog.setExceptionType(
                    throwable.getClass().getSimpleName()
            );

            failureLog.setExceptionMessage(
                    throwable.getMessage()
            );

            failureLog.setStackTrace(
                    getStackTraceAsString(throwable)
            );
        }
        String category = ExceptionCategorizer.categorize(
                failureLog.getExceptionType(),
                failureLog.getExceptionMessage()
        );

        failureLog.setCategory(category);

        double confidence = ExceptionCategorizer.confidence(category);
        failureLog.setConfidence(confidence);

        boolean autoFixSafe = ExceptionCategorizer.isAutoFixSafe(category, confidence);
        failureLog.setAutoFixSafe(autoFixSafe);

        failureLog.setClassificationSource("RULE_ENGINE");

        failureLog.setBrowser(browser);
        failureLog.setEnvironment(environment);
        failureLog.setReportPath(reportPath);
        failureLog.setScreenshotPath(screenshotPath);
        failureLog.setTimestamp(LocalDateTime.now().toString());

        FailureJsonWriter.writeFailure(failureLog);
    }

    private static String getStackTraceAsString(Throwable throwable) {

        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);

        throwable.printStackTrace(pw);

        return sw.toString();
    }
}
