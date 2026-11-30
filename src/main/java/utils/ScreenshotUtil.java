package utils;

import driver.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ScreenshotUtil {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotUtil.class);
    private static final Path DIR = Paths.get("target", "screenshots");

    private ScreenshotUtil() {
    }

    /**
     * PNG bytes of the current browser, or null if none is available. Never throws.
     */
    public static byte[] captureBytes() {
        try {
            WebDriver driver = DriverFactory.getDriver();
            if (!(driver instanceof TakesScreenshot)) {
                log.warn("No browser available for screenshot");
                return null;
            }
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            // a screenshot problem must never hide the real test failure
            log.error("Screenshot capture failed", e);
            return null;
        }
    }

    /**
     * Saves a screenshot as target/screenshots/<fileName>.png and returns the path, or null.
     */
    public static Path save(String fileName) {
        byte[] png = captureBytes();
        if (png == null) {
            return null;
        }
        try {
            Files.createDirectories(DIR);
            Path file = DIR.resolve(fileName + ".png");
            Files.write(file, png);
            log.info("Screenshot saved: {}", file.toAbsolutePath());
            return file;
        } catch (IOException e) {
            log.error("Could not save screenshot {}", fileName, e);
            return null;
        }
    }
}
