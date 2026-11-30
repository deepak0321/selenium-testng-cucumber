package testng.listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(RetryAnalyzer.class);

    // -Dretry.max=2 overrides; default is 1 retry
    private static final int MAX_RETRIES = Integer.getInteger("retry.max", 1);

    // One analyzer instance can serve every DataProvider row, so count per method + row
    private final Map<String, Integer> attempts = new ConcurrentHashMap<>();

    @Override
    public boolean retry(ITestResult result) {
        String key = result.getMethod().getQualifiedName() + Arrays.toString(result.getParameters());
        int used = attempts.merge(key, 1, Integer::sum);

        if (used <= MAX_RETRIES) {
            log.warn("Retrying {} (retry {} of {})", key, used, MAX_RETRIES);
            return true;
        }
        return false;
    }
}
