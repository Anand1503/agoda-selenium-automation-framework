package com.agoda.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Logging utility with both static convenience methods and
 * class-level logger support.
 *
 * Static methods (backward compatible):
 *   LoggerUtils.info("message");
 *
 * Class-level logger (new):
 *   private static final Logger log = LoggerUtils.getLogger(MyClass.class);
 *   log.info("message from MyClass context");
 */
public class LoggerUtils {

    private static final Logger logger = LogManager.getLogger(LoggerUtils.class);

    // ==================== CLASS-LEVEL LOGGER ====================

    /**
     * Returns a class-specific Logger for richer logging context.
     * Usage: private static final Logger log = LoggerUtils.getLogger(MyPage.class);
     */
    public static Logger getLogger(Class<?> clazz) {
        return LogManager.getLogger(clazz);
    }

    // ==================== STATIC CONVENIENCE METHODS ====================

    public static void info(String message) {
        logger.info(message);
    }

    public static void error(String message) {
        logger.error(message);
    }

    public static void warn(String message) {
        logger.warn(message);
    }

    public static void debug(String message) {
        logger.debug(message);
    }

    public static void error(String message, Throwable throwable) {
        logger.error(message, throwable);
    }
}
