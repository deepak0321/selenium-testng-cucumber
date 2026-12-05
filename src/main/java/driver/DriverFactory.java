package driver;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import utils.ConfigReader;

import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URL;
import java.net.MalformedURLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final Logger log = LoggerFactory.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static void createDriver(String browser) {

        boolean headless =
                Boolean.parseBoolean(
                        ConfigReader.getConfigValue("headless"));

        log.info("Starting browser: {}", browser);

        WebDriver existing = DRIVER.get();

        if (existing != null) {
            return;
        }

        WebDriver webDriver =
                build(browser, headless);

        DRIVER.set(webDriver);
    }

    public static WebDriver getDriver() {
        WebDriver webDriver = DRIVER.get();
        if (webDriver == null) {
            throw new IllegalStateException("No WebDriver On Thread " + Thread.currentThread().getName() + ". Call DriverFactory.createDriver() first.");
        }
        return webDriver;
    }

    public static void quitDriver() {
        WebDriver webDriver = DRIVER.get();
        try {
            if (webDriver != null) {
                webDriver.quit();
            }
        } finally {
            DRIVER.remove();
        }
    }

    private static WebDriver build(String browser, boolean headless) {

        String execution = ConfigReader.getConfigValue("execution");

        boolean remote = execution.equalsIgnoreCase("remote");

        switch (browser) {

            case "chrome": {

                ChromeOptions options = new ChromeOptions();

                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080");
                }

                return remote ? createRemoteDriver(options) : new ChromeDriver(options);
            }

            case "firefox": {

                FirefoxOptions options = new FirefoxOptions();

                if (headless) {
                    options.addArguments("--headless", "--width=1920", "--height=1080");
                }

                return remote ? createRemoteDriver(options) : new FirefoxDriver(options);
            }

            case "edge": {

                EdgeOptions options = new EdgeOptions();

                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080");
                }

                return remote ? createRemoteDriver(options) : new EdgeDriver(options);
            }

            default:
                throw new IllegalArgumentException("Unsupported browser: " + browser);
        }
    }

    private static WebDriver createRemoteDriver(Capabilities capabilities) {

        try {

            String gridUrl = ConfigReader.getConfigValue("grid.url");

            return new RemoteWebDriver(new URL(gridUrl), capabilities);

        } catch (MalformedURLException e) {

            throw new RuntimeException("Invalid Grid URL", e);
        }
    }
}
