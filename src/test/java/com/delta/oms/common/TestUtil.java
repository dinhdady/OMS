package com.delta.oms.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class TestUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public static String asJsonString(final Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T fromJsonString(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static ResultActions performGet(MockMvc mockMvc, String url) throws Exception {
        return mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"));
    }

    public static ResultActions performPost(MockMvc mockMvc, String url, Object body) throws Exception {
        return mockMvc.perform(post(url)
                .contentType("application/json")
                .content(asJsonString(body)))
                .andExpect(content().contentType("application/json"));
    }

    public static ResultActions performPut(MockMvc mockMvc, String url, Object body) throws Exception {
        return mockMvc.perform(put(url)
                .contentType("application/json")
                .content(asJsonString(body)))
                .andExpect(content().contentType("application/json"));
    }

    public static ResultActions performDelete(MockMvc mockMvc, String url) throws Exception {
        return mockMvc.perform(delete(url))
                .andExpect(content().contentType("application/json"));
    }

    public static void logTestInfo(String testName, String details) {
        System.out.println("=== TEST: " + testName + " ===");
        System.out.println("Details: " + details);
        System.out.println("==============================");
    }

    public static void logTestResult(String testName, boolean passed) {
        System.out.println("=== TEST RESULT: " + testName + " ===");
        System.out.println("Status: " + (passed ? "PASSED" : "FAILED"));
        System.out.println("==============================");
    }
}
