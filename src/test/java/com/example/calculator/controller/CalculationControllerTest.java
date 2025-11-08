package com.example.calculator.controller;

import com.example.calculator.model.CalculationHistory;
import com.example.calculator.service.CalculationService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CalculationController.class)
class CalculationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CalculationService service;

    @Test
    void testCalculate_ValidExpression() throws Exception {
        // Mock behavior
        Mockito.when(service.evaluateExpression("2+2")).thenReturn("4");

        // Send POST request
        mockMvc.perform(post("/api/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"expression\": \"2+2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expression").value("2+2"))
                .andExpect(jsonPath("$.result").value("4"));
    }

    @Test
    void testCalculate_InvalidExpression() throws Exception {
        Mockito.when(service.evaluateExpression(anyString()))
                .thenThrow(new RuntimeException("Invalid expression"));

        mockMvc.perform(post("/api/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"expression\": \"2++2\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid expression"));
    }

    @Test
    void testGetHistory_ReturnsList() throws Exception {
        List<CalculationHistory> mockHistory = List.of(
                new CalculationHistory(1L, "2+2", "4"),
                new CalculationHistory(2L, "3*3", "9")
        );

        Mockito.when(service.getLast10()).thenReturn(mockHistory);

        mockMvc.perform(get("/api/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].expression").value("2+2"))
                .andExpect(jsonPath("$[1].result").value("9"));
    }
}