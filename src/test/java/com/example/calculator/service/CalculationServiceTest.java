package com.example.calculator.service;

import com.example.calculator.model.CalculationHistory;
import com.example.calculator.repository.CalculationHistoryRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculationServiceTest {

    @Mock
    private CalculationHistoryRepository repo;

    @InjectMocks
    private CalculationService service;

    private List<CalculationHistory> historyList;

    @BeforeEach
    void setUp() {
        historyList = new ArrayList<>();
        when(repo.findAll()).thenReturn(historyList);
    }

    @Test
    void testEvaluateExpression_Addition() {
        String result = service.evaluateExpression("2+3*4");
        assertEquals("14", result);
        verify(repo, times(1)).save(any(CalculationHistory.class));
    }

    @Test
    void testEvaluateExpression_ZeroCase() {
        String result = service.evaluateExpression("cos(90)");
        assertEquals("0", result); // handled as near-zero
    }

    @Test
    void testEvaluateExpression_InfinityCase() {
        String result = service.evaluateExpression("tan(90)");
        assertEquals("Infinity", result); // large number treated as Infinity
    }

    @Test
    void testGetLast10() {
        // 12 fake records
        for (int i = 1; i <= 12; i++) {
            historyList.add(new CalculationHistory((long) i, "expr" + i, String.valueOf(i)));
        }
        List<CalculationHistory> last10 = service.getLast10();
        assertEquals(10, last10.size());
        assertEquals("expr3", last10.get(0).getExpression()); // starts from the 3rd record
    }
}
