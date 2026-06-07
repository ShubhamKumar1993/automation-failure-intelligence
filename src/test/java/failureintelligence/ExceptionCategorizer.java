package failureintelligence;

public class ExceptionCategorizer {
    public static boolean isAutoFixSafe(String category, double confidence) {

        if (confidence < 0.85) {
            return false;
        }

        switch (category) {

            case "SYNCHRONIZATION_ISSUE":
            case "DOM_REFRESH_ISSUE":
            case "CLICK_INTERCEPTION_ISSUE":
            case "ELEMENT_NOT_READY":
            case "BROWSER_SESSION_LOST":
                return true;

            case "LOCATOR_ISSUE":
            case "ASSERTION_OR_TEST_DATA_ISSUE":
            case "BROWSER_DRIVER_COMPATIBILITY":
            case "WEBDRIVER_GENERAL_ISSUE":
            case "UNKNOWN":
            default:
                return false;
        }
    }

    public static String categorize(String exceptionType, String message) {

        if (exceptionType == null) {
            return "UNKNOWN";
        }

        switch (exceptionType) {

            case "TimeoutException":
                return "SYNCHRONIZATION_ISSUE";

            case "NoSuchElementException":
                return "LOCATOR_ISSUE";

            case "StaleElementReferenceException":
                return "DOM_REFRESH_ISSUE";

            case "ElementClickInterceptedException":
                return "CLICK_INTERCEPTION_ISSUE";

            case "ElementNotInteractableException":
                return "ELEMENT_NOT_READY";

            case "AssertionError":
                return "ASSERTION_OR_TEST_DATA_ISSUE";

            case "SessionNotCreatedException":
                return "BROWSER_DRIVER_COMPATIBILITY";

            case "WebDriverException":
                if (message != null && message.toLowerCase().contains("disconnected")) {
                    return "BROWSER_SESSION_LOST";
                }
                return "WEBDRIVER_GENERAL_ISSUE";

            default:
                return "UNKNOWN";
        }
    }

    public static double confidence(String category) {
        return category.equals("UNKNOWN") ? 0.30 : 0.95;
    }
}
