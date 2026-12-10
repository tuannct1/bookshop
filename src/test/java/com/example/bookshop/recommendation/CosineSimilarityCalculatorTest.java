package com.example.bookshop.recommendation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CosineSimilarityCalculatorTest {

    private CosineSimilarityCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new CosineSimilarityCalculator();
    }

    @Test
    @DisplayName("Hai vector giống hệt nhau phải có similarity = 1.0")
    void testIdenticalVectors() {
        Map<String, Double> vecA = Map.of("java", 0.5, "spring", 0.8);
        Map<String, Double> vecB = Map.of("java", 0.5, "spring", 0.8);

        double similarity = calculator.calculateSimilarity(vecA, vecB);
        assertEquals(1.0, similarity, 0.0001);
    }

    @Test
    @DisplayName("Hai vector không có từ nào chung phải có similarity = 0.0")
    void testOrthogonalVectors() {
        Map<String, Double> vecA = Map.of("java", 0.5);
        Map<String, Double> vecB = Map.of("python", 0.8);

        double similarity = calculator.calculateSimilarity(vecA, vecB);
        assertEquals(0.0, similarity, 0.0001);
    }

    @Test
    @DisplayName("Vector rỗng hoặc null phải trả về 0.0 và không bị lỗi chia cho 0")
    void testNullOrEmptyVectors() {
        Map<String, Double> validVec = Map.of("java", 0.5);

        assertEquals(0.0, calculator.calculateSimilarity(null, validVec));
        assertEquals(0.0, calculator.calculateSimilarity(validVec, null));
        assertEquals(0.0, calculator.calculateSimilarity(Collections.emptyMap(), validVec));
        assertEquals(0.0, calculator.calculateSimilarity(validVec, Collections.emptyMap()));
    }

    @Test
    @DisplayName("Hai vector tương đồng một phần phải nằm trong khoảng (0, 1)")
    void testPartialSimilarity() {
        Map<String, Double> vecA = Map.of("khoa_học", 0.7, "vũ_trụ", 0.5);
        Map<String, Double> vecB = Map.of("khoa_học", 0.6, "đời_sống", 0.4);

        double similarity = calculator.calculateSimilarity(vecA, vecB);
        assertTrue(similarity > 0.0 && similarity < 1.0);
    }
}
