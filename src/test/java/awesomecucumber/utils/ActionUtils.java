package awesomecucumber.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ActionUtils {

    public static void click(WebDriver driver,
                             WebDriverWait wait,
                             By locator,
                             String elementName) {

        try {
            FrameworkLogger.logger.info("Clicking: " + elementName);

            wait.until(ExpectedConditions
                            .elementToBeClickable(locator))
                    .click();

        } catch (Exception e) {
            FrameworkLogger.logger.error(
                    "Failed to click: " + elementName, e);
            throw e;
        }
    }
}
