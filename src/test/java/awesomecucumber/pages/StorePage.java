package awesomecucumber.pages;

import awesomecucumber.utils.FrameworkLogger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.nio.charset.StandardCharsets;
import java.util.List;
import awesomecucumber.utils.ActionUtils;

public class StorePage extends BasePage{
    @FindBy(css = "a[title='View cart']") private WebElement viewCartLink;
    @FindBy(xpath = "//h1[normalize-space()='Store']") private WebElement titleTxt;
    @FindBy(xpath = "//img") private List<WebElement> images;

    public StorePage(WebDriver driver) {
        super(driver);
    }

    public void addToCart(String productName) {

        try {
            String raw = "a[aria-label='Add “" + productName + "” to your cart']";
            byte[] bytes = raw.getBytes(StandardCharsets.UTF_8);
            String utf8Encoded = new String(bytes, StandardCharsets.UTF_8);

            By addToCartBtn = By.cssSelector(utf8Encoded);

            wait.until(ExpectedConditions.visibilityOf(titleTxt));
           // wait.until(ExpectedConditions.visibilityOfAllElements(images));
            wait.until(ExpectedConditions.elementToBeClickable(addToCartBtn)).click();
            wait.until(ExpectedConditions.elementToBeClickable(viewCartLink)).click();


        } catch (Exception e) {

            FrameworkLogger.logger.error(
                    "Exception in addToCart method for product: " + productName,
                    e);

            throw e;
        }
    }
}
