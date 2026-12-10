package com.example.bookshop.recommendation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TfIdfProcessorTest {

    private TfIdfProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new TfIdfProcessor();
    }

    @Test
    @DisplayName("Kiểm tra tính TF chính xác")
    void testComputeTf() {
        List<String> tokens = List.of("java", "spring", "java", "boot");
        Map<String, Double> tf = processor.computeTf(tokens);

        assertEquals(0.5, tf.get("java"), 0.0001);
        assertEquals(0.25, tf.get("spring"), 0.0001);
        assertEquals(0.25, tf.get("boot"), 0.0001);
    }

    @Test
    @DisplayName("Kiểm tra tính IDF: từ hiếm có IDF cao hơn từ phổ biến")
    void testComputeIdf() {
        List<String> doc1 = List.of("java", "programming");
        List<String> doc2 = List.of("java", "python");
        List<String> doc3 = List.of("java", "golang");

        Map<String, Double> idf = processor.computeIdf(List.of(doc1, doc2, doc3));

        // "java" xuất hiện ở cả 3 doc => df = 3
        // "python" chỉ xuất hiện ở 1 doc => df = 1
        // Do đó IDF("python") phải lớn hơn IDF("java")
        assertTrue(idf.get("python") > idf.get("java"));
    }

    @Test
    @DisplayName("Kiểm tra tính vector TF-IDF và xử lý rỗng")
    void testComputeTfIdfVector() {
        assertTrue(processor.computeTf(null).isEmpty());
        assertTrue(processor.computeIdf(null).isEmpty());
        assertTrue(processor.computeTfIdfVector(null, null).isEmpty());

        Map<String, Double> tf = Map.of("java", 0.5);
        Map<String, Double> idf = Map.of("java", 1.8);
        Map<String, Double> vector = processor.computeTfIdfVector(tf, idf);

        assertEquals(0.9, vector.get("java"), 0.0001);
    }
}
