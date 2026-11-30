package testng.tests;

import driver.DriverFactory;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import testng.base.BaseTest;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DriverIsolationTest extends BaseTest {

    private static final Map<String, String> SESSION_BY_THREAD = new ConcurrentHashMap<>();
    private static final Set<String> SEEN_SESSIONS = ConcurrentHashMap.newKeySet();

    @Test(invocationCount = 20, threadPoolSize = 5, groups = {"smoke"})
    public void eachThreadHasItsOwnBrowser() {
        WebDriver driver = DriverFactory.getDriver();
        String session = ((RemoteWebDriver) driver).getSessionId().toString();
        String thread = Thread.currentThread().getName();

        // Mark this browser with a unique value, then confirm nobody overwrote it
        String marker = UUID.randomUUID().toString();
        driver.get("about:blank");
        ((JavascriptExecutor) driver).executeScript("window.name = arguments[0];", marker);

        try {
            Thread.sleep(300);                       // give other threads time to interfere
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Object after = ((JavascriptExecutor) driver).executeScript("return window.name;");
        Assert.assertEquals(after, marker, "Another thread touched this browser");

        // Same thread, same session. Different test run on that thread gets a NEW session.
        Assert.assertTrue(SEEN_SESSIONS.add(session),
                "Session " + session + " was handed out twice (thread " + thread + ")");
    }
}
