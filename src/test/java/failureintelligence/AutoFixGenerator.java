package failureintelligence;


    public class AutoFixGenerator {

        public AutoFixResult generateFix(FailureAnalysisModel failure) {

            if (failure.getConfidenceScore() < 0.8) {
                return new AutoFixResult(false, "Confidence score is below 0.8. Auto fix skipped.");
            }

            String exception = failure.getExceptionType();

            if (exception.contains("NoSuchElementException")) {
                return noSuchElementFix(failure);
            }

            if (exception.contains("TimeoutException")) {
                return timeoutFix(failure);
            }

            if (exception.contains("StaleElementReferenceException")) {
                return staleElementFix(failure);
            }

            if (exception.contains("ElementClickInterceptedException")) {
                return clickInterceptedFix(failure);
            }

            return new AutoFixResult(false, "No safe auto fix available for: " + exception);
        }

        private AutoFixResult noSuchElementFix(FailureAnalysisModel failure) {
            String fix = """
                Issue: NoSuchElementException

                Recommended Fix:
                Add explicit wait before interacting with element.

                Example:
                WebElement element = new WebDriverWait(driver, Duration.ofSeconds(20))
                        .until(ExpectedConditions.visibilityOfElementLocated(%s));
                """.formatted(failure.getLocator());

            return new AutoFixResult(true, fix);
        }

        private AutoFixResult timeoutFix(FailureAnalysisModel failure) {
            String fix = """
                Issue: TimeoutException

                Recommended Fix:
                Increase wait timeout and verify page load condition.

                Example:
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
                """;

            return new AutoFixResult(true, fix);
        }

        private AutoFixResult staleElementFix(FailureAnalysisModel failure) {
            String fix = """
                Issue: StaleElementReferenceException

                Recommended Fix:
                Re-locate element before performing action.

                Example:
                WebElement element = new WebDriverWait(driver, Duration.ofSeconds(20))
                        .until(ExpectedConditions.refreshed(
                            ExpectedConditions.elementToBeClickable(%s)
                        ));
                """.formatted(failure.getLocator());

            return new AutoFixResult(true, fix);
        }

        private AutoFixResult clickInterceptedFix(FailureAnalysisModel failure) {
            String fix = """
                Issue: ElementClickInterceptedException

                Recommended Fix:
                Scroll element into view before clicking.

                Example:
                WebElement element = driver.findElement(%s);
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
                element.click();
                """.formatted(failure.getLocator());

            return new AutoFixResult(true, fix);
        }
    }