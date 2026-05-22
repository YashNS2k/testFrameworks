package listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Re-runs a failed test up to MAX_RETRY times.
 *
 * Interview talking points:
 * - Hooked into tests via @Test(retryAnalyzer = RetryAnalyzer.class)
 *   OR globally via IAnnotationTransformer
 * - Caveat: retry can MASK genuine flaky bugs — use carefully.
 *   Most teams allow 1 retry, log the flakiness, and triage.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int count = 0;
    private static final int MAX_RETRY = 1;

    @Override
    public boolean retry(ITestResult result) {
        if (count < MAX_RETRY) {
            count++;
            return true;
        }
        return false;
    }
}
