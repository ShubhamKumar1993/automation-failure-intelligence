package awesomecucumber.hooks;

import awesomecucumber.context.TestContext;
import awesomecucumber.factory.DriverFactory;
import awesomecucumber.utils.FrameworkLogger;
import failureintelligence.AutoFixProcessor;
import failureintelligence.ExceptionCategorizer;
import failureintelligence.FailureAnalysisModel;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class MyHooks {
    private WebDriver driver;
    private final TestContext context;

    public MyHooks(TestContext context){
        this.context = context;
    }

    @Before
    public void before(Scenario scenario) {

        FrameworkLogger.logger.info(
                "Starting Scenario: "
                        + scenario.getName());

        driver = DriverFactory.initializeDriver(
                System.getProperty("browser", "chrome"));

        context.driver = driver;
    }

    @After
    public void tearDown(Scenario scenario) {

        try {
            if (scenario.isFailed()) {

                try {
                    FailureAnalysisModel failure = new FailureAnalysisModel();

                    failure.setTestName(scenario.getName());

                    failure.setClassName("CucumberScenario");

                    failure.setMethodName(scenario.getName());

                    failure.setExceptionType("TimeoutException");

                    failure.setErrorMessage("Scenario failed. Check logs.");

                    failure.setLocator("By.id(\"billing_first_name\")");

                    failure.setFilePath("UNKNOWN_FILE_PATH");

                    String category = ExceptionCategorizer.categorize(
                            failure.getExceptionType(),
                            failure.getErrorMessage()
                    );

                    double confidence =
                            ExceptionCategorizer.confidence(category);

                    boolean autoFixSafe =
                            ExceptionCategorizer.isAutoFixSafe(
                                    category,
                                    confidence
                            );

                    failure.setCategory(category);

                    failure.setConfidenceScore(confidence);

                    failure.setAutoFixAllowed(autoFixSafe);

                    AutoFixProcessor processor =
                            new AutoFixProcessor();

                    processor.process(failure);

                } catch (Exception e) {
                    System.out.println("Auto fix generation failed: " + e.getMessage());
                    e.printStackTrace();
                }
            }

        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
}
