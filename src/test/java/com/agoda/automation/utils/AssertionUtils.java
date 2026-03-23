package com.agoda.automation.utils;

import org.testng.Assert;

/**
 * Centralized assertion utility with auto-logging.
 * Wraps TestNG assertions to add info-level logging before each assertion,
 * making test reports more readable without manual log calls.
 *
 * Usage:
 *   AssertionUtils.assertTrue(condition, "Results should be displayed");
 *   AssertionUtils.assertEquals(actual, expected, "Hotel name matches");
 */
public class AssertionUtils {

    public static void assertTrue(boolean condition, String message) {
        LoggerUtils.info("[ASSERT] assertTrue: " + message);
        Assert.assertTrue(condition, message);
    }

    public static void assertFalse(boolean condition, String message) {
        LoggerUtils.info("[ASSERT] assertFalse: " + message);
        Assert.assertFalse(condition, message);
    }

    public static void assertEquals(String actual, String expected, String message) {
        LoggerUtils.info("[ASSERT] assertEquals: " + message + " | expected='" + expected + "', actual='" + actual + "'");
        Assert.assertEquals(actual, expected, message);
    }

    public static void assertEquals(int actual, int expected, String message) {
        LoggerUtils.info("[ASSERT] assertEquals: " + message + " | expected=" + expected + ", actual=" + actual);
        Assert.assertEquals(actual, expected, message);
    }

    public static void assertNotNull(Object obj, String message) {
        LoggerUtils.info("[ASSERT] assertNotNull: " + message);
        Assert.assertNotNull(obj, message);
    }

    public static void assertNotEmpty(String value, String message) {
        LoggerUtils.info("[ASSERT] assertNotEmpty: " + message + " | value='" + value + "'");
        Assert.assertFalse(value == null || value.isEmpty(), message);
    }

    public static void assertGreaterThan(int actual, int threshold, String message) {
        LoggerUtils.info("[ASSERT] assertGreaterThan: " + message + " | actual=" + actual + " > " + threshold);
        Assert.assertTrue(actual > threshold, message + " (actual=" + actual + ", threshold=" + threshold + ")");
    }
}
