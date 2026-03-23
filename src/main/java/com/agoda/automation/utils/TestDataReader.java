package com.agoda.automation.utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Utility to read test data from JSON files in the classpath.
 * Files should be placed in src/test/resources/testdata/.
 *
 * Usage:
 *   JSONObject data = TestDataReader.getTestData("search_tests.json");
 *   JSONArray tests = data.getJSONArray("searchTests");
 */
public class TestDataReader {

    private static final String TEST_DATA_DIR = "testdata/";

    public static JSONObject getTestData(String fileName) {
        String path = TEST_DATA_DIR + fileName;
        try (InputStream is = TestDataReader.class.getClassLoader().getResourceAsStream(path)) {
            if (is == null) {
                LoggerUtils.error("Test data file not found: " + path);
                throw new RuntimeException("Test data file not found: " + path);
            }
            String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            LoggerUtils.info("Loaded test data from: " + path);
            return new JSONObject(content);
        } catch (IOException e) {
            LoggerUtils.error("Failed to read test data: " + path, e);
            throw new RuntimeException("Failed to read test data: " + path, e);
        }
    }

    public static JSONArray getTestArray(String fileName, String arrayKey) {
        return getTestData(fileName).getJSONArray(arrayKey);
    }

    public static String getString(JSONObject obj, String key, String defaultValue) {
        return obj.optString(key, defaultValue);
    }

    public static int getInt(JSONObject obj, String key, int defaultValue) {
        return obj.optInt(key, defaultValue);
    }
}
