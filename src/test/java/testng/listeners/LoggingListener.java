package testng.listeners;

import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.testng.*;
import utils.ScreenshotUtil;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

public class LoggingListener implements IInvokedMethodListener, ITestListener {

    private static final Logger log = LoggerFactory.getLogger(LoggingListener.class);
    private static final AtomicInteger SEQ = new AtomicInteger();

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod()) {
            MDC.put("test", describe(result));
            MDC.put("testFile", fileName(result));
        }
    }

    @Override
    public void onTestFailure(ITestResult r) {
        log.error("FAIL  {}", describe(r), r.getThrowable());
        captureEvidence();
    }

    @Override
    public void onTestSkipped(ITestResult r) {
        if (r.wasRetried()) {
            log.warn("RETRY {} failed: {}", describe(r),
                    r.getThrowable() == null ? "unknown" : r.getThrowable().toString());
            captureEvidence();
        } else {
            log.warn("SKIP  {}", describe(r));
        }
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        // clear after @AfterMethod so the "Closing browser" line lands in the test's file
        if (method.getTestMethod().isAfterMethodConfiguration()) {
            MDC.clear();
        }
    }

    @Override public void onTestStart(ITestResult r)   { log.info("START {}", describe(r)); }
    @Override public void onTestSuccess(ITestResult r) { log.info("PASS  {}", describe(r)); }

    private String describe(ITestResult r) {
        Object[] p = r.getParameters();
        String name = r.getMethod().getMethodName();
        return p.length == 0 ? name : name + Arrays.toString(p);
    }

    /** Safe, unique, sortable: 003_formsTest_Deepak_Raj */
    private String fileName(ITestResult r) {
        String raw = describe(r).replaceAll("[^A-Za-z0-9._-]+", "_");
        if (raw.length() > 100) raw = raw.substring(0, 100);
        return String.format("%03d_%s", SEQ.incrementAndGet(), raw);
    }

    private void captureEvidence() {
        String name = MDC.get("testFile");
        if (name == null) {
            name = "unknown";
        }

        Path png = ScreenshotUtil.save(name);                       // also logs the path
        attach("Screenshot", "image/png", "png", png);

        Path testLog = Paths.get("target", "logs", "tests", name + ".log");
        attach("Test log", "text/plain", "log", testLog);
    }

    private void attach(String title, String type, String ext, Path file) {
        if (file == null || !Files.exists(file)) {
            return;
        }
        try {
            byte[] content = Files.readAllBytes(file);
            Allure.attachment(title, new ByteArrayInputStream(content));
        } catch (IOException e) {
            log.error("Could not attach {}", file, e);
        }
    }

}
