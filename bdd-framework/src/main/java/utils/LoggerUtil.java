package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Centralized logger access. Each class calls getLogger(SomeClass.class).
 *
 * Why not just use Log4j directly in every class? It's fine to — this wrapper
 * exists in case you want to add per-test correlation IDs (MDC) later, or
 * swap to SLF4J. Interview-friendly to mention you DID think about this.
 */
public class LoggerUtil {

    public static Logger getLogger(Class<?> clazz) {
        return LogManager.getLogger(clazz);
    }
}
