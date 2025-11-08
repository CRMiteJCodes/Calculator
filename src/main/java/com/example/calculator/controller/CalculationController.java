package com.example.calculator.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.calculator.model.CalculationHistory;
import com.example.calculator.service.CalculationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
public class CalculationController {
    
    @Autowired
    private CalculationService service;

    @PostMapping("/calculate")
    public ResponseEntity<Map<String, Object>> calculate(@RequestBody Map<String, String> request) {
        try{
            String expression = request.get("expression");
            String result = service.evaluateExpression(expression);
            return ResponseEntity.ok(Map.of("expression", expression, "result", result));
        }
        catch(Exception e){
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }

    }

    @GetMapping("/history")
    public List<CalculationHistory> getHistory() {
        return service.getLast10();
    }
    
}
