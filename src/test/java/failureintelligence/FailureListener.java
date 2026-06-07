package failureintelligence;

import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class FailureListener implements ITestListener, ISuiteListener {

    @Override
    public void onTestFailure(ITestResult result) {

        String browser = System.getProperty("browser", "chrome");
        String environment = System.getProperty("env", "stage");
        String reportPath = System.getProperty("extent.reporter.spark.out");
        String screenshotPath = "";

        FailureCollector.collectFailure(
                result,
                browser,
                environment,
                reportPath,
                screenshotPath
        );
    }

    @Override
    public void onFinish(ISuite suite) {
        FailureSummaryGenerator.generateSummary();
        AIAnalysisInputGenerator.generateAIInput();
        AIAnalysisPromptGenerator.generatePrompt();
        String aiEnabled = System.getProperty(
                "ai.enabled",
                "false"
        );
        if (aiEnabled.equalsIgnoreCase("true")) {
            String aiResponse = AIClient.analyze();
            AIAnalysisOutputWriter.writeOutput(aiResponse);
        }
        AIAnalysisResult result =
                AIResponseParser.parse();

        if (result != null) {

            System.out.println("\n===== AI ANALYSIS =====");

            System.out.println("Overall Root Cause: "
                    + result.getOverallRootCause());

            System.out.println("Top Category: "
                    + result.getTopCategory());

            if (result.getRecommendations() != null) {

                for (AIRecommendation recommendation
                        : result.getRecommendations()) {

                    System.out.println("\nCategory: "
                            + recommendation.getCategory());

                    System.out.println("Fix: "
                            + recommendation.getSuggestedFix());

                    System.out.println("Confidence: "
                            + recommendation.getConfidence());
                }
            }

        }
        String simpleDemo = System.getProperty("demo.simple", "false");

        if (simpleDemo.equalsIgnoreCase("true")) {
            SimpleDemoDataGenerator.generateSimpleDemoData();
        }

        DashboardDataGenerator.generateDashboardData();
        SimpleDashboardGenerator.generateDashboardHtml();

        String demoData = System.getProperty("demo.data", "false");

        if (demoData.equalsIgnoreCase("true")) {
            DemoDataGenerator.generateDemoHistory();
        }

        MasterDashboardDataGenerator.generateMasterDashboardData();
        MasterDashboardHtmlGenerator.generateMasterDashboardHtml();
    }

}