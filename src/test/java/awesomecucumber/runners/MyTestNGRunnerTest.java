package awesomecucumber.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@CucumberOptions(
        features = "src/test/resources/awesomecucumber",
        glue = "awesomecucumber",
        plugin = {
                "pretty",
                "html:target/cucumber/cucumber.html",
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:"
        }
)
public class MyTestNGRunnerTest extends AbstractTestNGCucumberTests {
    public static String extentReportPath;
    public static String failureLogFolderPath;

    static {
        String dateTime = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter
                        .ofPattern("yyyy-MM-dd_HH-mm-ss"));

        extentReportPath = "target/ExtentReport/ExtentReport_" + dateTime + ".html";

        failureLogFolderPath = "target/FailureLogs/" + dateTime;

        System.setProperty(
                "extent.reporter.spark.out",
                extentReportPath
        );

        System.setProperty(
                "failure.logs.path",
                failureLogFolderPath
        );
    }

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
