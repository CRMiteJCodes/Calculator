package com.example.calculator.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.calculator.model.CalculationHistory;
import com.example.calculator.repository.CalculationHistoryRepository;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;;

@Service
public class CalculationService {

    @Autowired
    private CalculationHistoryRepository repo;

    public String evaluateExpression(String expression) {
        try {
            Expression exp = new ExpressionBuilder(expression)
                    .functions(
                            new net.objecthunter.exp4j.function.Function("sin", 1) {
                                @Override
                                public double apply(double... args) {
                                    return Math.sin(Math.toRadians(args[0]));
                                }
                            },
                            new net.objecthunter.exp4j.function.Function("cos", 1) {
                                @Override
                                public double apply(double... args) {
                                    return Math.cos(Math.toRadians(args[0]));
                                }
                            },
                            new net.objecthunter.exp4j.function.Function("tan", 1) {
                                @Override
                                public double apply(double... args) {
                                    return Math.tan(Math.toRadians(args[0]));
                                }
                            },
                            new net.objecthunter.exp4j.function.Function("log", 1) {
                                @Override
                                public double apply(double... args) {
                                    return Math.log10(args[0]);
                                }
                            })
                    .build();
            double result = exp.evaluate();
            saveCalculation(expression, result);
            //handle special cases
            if(Double.isNaN(result)){
                return "Invalid expression";
            }
            else if(result>1e15){
                return "Infinity";
            }
            else if(result<-1e15){
                return "-Infinity";
            }
            else if(Math.abs(result)<1e-15){
                return "0";
            }
            //formatting
            if(result % 1 == 0){
                return String.valueOf((long) result);
            }
            else{
                return String.valueOf(result);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid expression: " + expression);
        }
    }
    private void saveCalculation(String expression, double result){
        repo.save(new CalculationHistory(null, expression, String.valueOf(result)));

        //Keep only last 10
        List<CalculationHistory> all = repo.findAll();
        if(all.size()>10){
            repo.delete(all.get(0));//delete oldest
        }
    }
    public List<CalculationHistory> getLast10(){
        List<CalculationHistory> all = repo.findAll();
        int size = all.size();
        return all.subList(Math.max(size - 10, 0), size);
    }
}
