package pages;

import driver.DriverFactory;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.ConfigReader;

import java.time.Duration;
import java.util.function.Predicate;

public abstract class BasePage {

    private static final Logger log = LoggerFactory.getLogger(BasePage.class);

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage() {
        this.driver = DriverFactory.getDriver();
        int seconds = Integer.parseInt(ConfigReader.getConfigValue("explicit.wait.seconds"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(seconds));
        // retry instead of failing when the DOM refreshes under us
        this.wait.ignoring(StaleElementReferenceException.class, NoSuchShadowRootException.class);
        log.debug("{} created, explicit wait = {}s", getClass().getSimpleName(), seconds);
    }

    public abstract boolean isPageLoaded();

    // ---------- wait helpers ----------

    protected WebElement waitForVisible(By locator) {
        log.debug("Waiting for visible: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void waitForInvisible(By locator) {
        log.debug("Waiting for invisible: {}", locator);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        log.debug("Waiting for clickable: {}", locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected WebElement waitForElement(By locator) {
        log.debug("Waiting for element to be present: {}", locator);
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    // ---------- actions ----------

    protected void click(By locator) {
        log.info("Click {}", locator);
        waitForClickable(locator).click();
    }

    protected void click(WebElement element) {
        log.info("Click element {}", element);
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
    }

    private static boolean looksSensitive(By locator) {
        String s = locator.toString().toLowerCase();
        return s.contains("password") || s.contains("pwd") || s.contains("otp") || s.contains("token");
    }

    protected void type(By locator, String value) {
        log.info("Type '{}' into {}", looksSensitive(locator) ? "[MASKED]" : value, locator);
        WebElement element = waitForVisible(locator);
        click(element);
        element.clear();
        element.sendKeys(value);
    }

    protected String text(By locator) {
        String value = wait.until(d -> {
            WebElement element = d.findElement(locator);
            return element.isDisplayed() ? element.getText() : null;   // null means retry
        });
        log.debug("Text of {} = '{}'", locator, value);
        return value;
    }

    // ---------- state checks (return false instead of throwing) ----------

    protected boolean isVisible(By locator) {
        try {
            return waitForVisible(locator).isDisplayed();
        } catch (TimeoutException e) {
            log.warn("Not visible within timeout: {}", locator);
            return false;
        }
    }

    protected boolean isInvisible(By locator) {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
        } catch (TimeoutException e) {
            log.warn("Still visible after timeout: {}", locator);
            return false;
        }
    }

    // ---------- shadow DOM ----------

    protected WebElement findShadowElement(By hostLocator, By innerLocator) {
        log.debug("Finding shadow element {} inside host {}", innerLocator, hostLocator);
        WebElement host = wait.until(ExpectedConditions.presenceOfElementLocated(hostLocator));
        return wait.until(_ -> host.getShadowRoot().findElement(innerLocator));
    }

    // ----------- iframe --------------------

    protected void switchToFrame(By locator) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator));
    }

    protected void switchToParent() {
        driver.switchTo().parentFrame();
    }

    protected void switchToMainContent() {
        driver.switchTo().defaultContent();
    }

    // ------------ Windows & Tabs ---------------

    protected String getCurrentWindow() {
        return driver.getWindowHandle();
    }

    protected void switchToWindow(Predicate<WebDriver> condition) {

        wait.until(driver -> {

            for (String handle : driver.getWindowHandles()) {

                driver.switchTo().window(handle);

                if (condition.test(driver)) {
                    return true;
                }
            }

            return false;
        });
    }

    // ------------- Alerts -----------------------
    protected Alert waitForAlert() {
        return wait.until(ExpectedConditions.alertIsPresent());
    }


}