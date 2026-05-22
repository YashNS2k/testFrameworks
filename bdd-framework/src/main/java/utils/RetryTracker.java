package utils;

import org.apache.logging.log4j.Logger;

import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks which scenarios get retried and how often. The DUMB version of retry
 * is "retry every failing test up to N times" — this masks real bugs and lets
 * flaky tests live forever.
 *
 * The smart version (this one):
 *   - Records every retry (scenario name, attempt #, failure reason, timestamp)
 *   - Writes to test-output/flaky-tests.csv at suite end
 *   - That CSV becomes the input for a weekly "triage the top 5 flaky tests" ritual
 *
 * Interview answer:
 *   "We do retry on failure, but we ALSO log every retry to a flaky-tests report.
 *    A test that needs retry is a yellow flag — passing on retry isn't really
 *    passing. The dev/QA team triages the top-N flaky tests every sprint."
 */
public class RetryTracker {

    private static final Logger log = LoggerUtil.getLogger(RetryTracker.class);
    private static final Map<String, RetryRecord> records = new ConcurrentHashMap<>();
    private static final String OUTPUT_FILE = "test-output/flaky-tests.csv";

    public static void recordRetry(String scenarioName, int attemptNumber, String failureReason) {
        records.compute(scenarioName, (k, existing) -> {
            if (existing == null) {
                return new RetryRecord(scenarioName, attemptNumber, failureReason);
            }
            existing.attempts = attemptNumber;
            existing.lastFailure = failureReason;
            return existing;
        });
        log.warn("FLAKY | scenario='{}' | attempt={} | reason={}",
                scenarioName, attemptNumber, truncate(failureReason));
    }

    public static void recordRecovery(String scenarioName) {
        RetryRecord r = records.get(scenarioName);
        if (r != null) {
            r.recoveredOnRetry = true;
            log.warn("RECOVERED_ON_RETRY | scenario='{}' | attempts={}", scenarioName, r.attempts);
        }
    }

    /**
     * Called at suite end. Writes flaky-tests.csv with one row per retried scenario.
     */
    public static void flush() {
        if (records.isEmpty()) {
            log.info("No flaky tests this run — nothing to report");
            return;
        }

        try (FileWriter w = new FileWriter(OUTPUT_FILE)) {
            w.write("timestamp,scenario,attempts,recovered_on_retry,last_failure_reason\n");
            String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            for (RetryRecord r : records.values()) {
                w.write(String.format("%s,\"%s\",%d,%s,\"%s\"%n",
                        now,
                        r.scenarioName,
                        r.attempts,
                        r.recoveredOnRetry,
                        truncate(r.lastFailure).replace("\"", "'")
                ));
            }
            log.warn("Flaky-test report written: {} scenarios | {}", records.size(), OUTPUT_FILE);
        } catch (IOException e) {
            log.error("Failed to write flaky-tests.csv", e);
        }
    }

    private static String truncate(String s) {
        if (s == null) return "";
        return s.length() > 200 ? s.substring(0, 200) + "..." : s;
    }

    private static class RetryRecord {
        String scenarioName;
        int attempts;
        boolean recoveredOnRetry;
        String lastFailure;

        RetryRecord(String name, int attempt, String reason) {
            this.scenarioName = name;
            this.attempts = attempt;
            this.lastFailure = reason;
            this.recoveredOnRetry = false;
        }
    }
}
