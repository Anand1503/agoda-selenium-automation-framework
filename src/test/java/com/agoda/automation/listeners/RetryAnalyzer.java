package com.agoda.automation.listeners;

import com.agoda.automation.config.ConfigReader;
import com.agoda.automation.utils.LoggerUtils;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * TestNG Retry Analyzer for re-running failed tests.
 * Retry count is configured via config.properties (retry.count).
 * Default: 1 retry.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int retryCount = 0;

    private int getMaxRetryCount() {
        try {
            return Integer.parseInt(ConfigReader.getProperty("retry.count", "1"));
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    @Override
    public boolean retry(ITestResult result) {
        int maxRetry = getMaxRetryCount();
        if (retryCount < maxRetry) {
            retryCount++;
            LoggerUtils.warn("[RetryAnalyzer] Retrying test '" + result.getName()
                    + "' — attempt " + retryCount + "/" + maxRetry);
            return true;
        }
        return false;
    }
}
