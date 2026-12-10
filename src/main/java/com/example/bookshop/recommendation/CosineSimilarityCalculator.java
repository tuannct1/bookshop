package com.example.bookshop.recommendation;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CosineSimilarityCalculator {

    /**
     * Tính Cosine Similarity giữa 2 vector TF-IDF:
     * similarity(A, B) = (A . B) / (||A|| * ||B||)
     *
     * @param vecA Vector A (dạng sparse map: term -> trọng số)
     * @param vecB Vector B (dạng sparse map: term -> trọng số)
     * @return Điểm tương đồng trong đoạn [0.0, 1.0], làm tròn 4 chữ số thập phân
     */
    public double calculateSimilarity(Map<String, Double> vecA, Map<String, Double> vecB) {
        if (vecA == null || vecA.isEmpty() || vecB == null || vecB.isEmpty()) {
            return 0.0;
        }

        // Tối ưu duyệt qua vector có kích thước nhỏ hơn để tính dot product
        Map<String, Double> small = vecA.size() <= vecB.size() ? vecA : vecB;
        Map<String, Double> large = vecA.size() <= vecB.size() ? vecB : vecA;

        double dotProduct = 0.0;
        for (Map.Entry<String, Double> entry : small.entrySet()) {
            Double valLarge = large.get(entry.getKey());
            if (valLarge != null) {
                dotProduct += entry.getValue() * valLarge;
            }
        }

        if (dotProduct <= 0.0) {
            return 0.0;
        }

        // Tính norm A
        double normSumA = 0.0;
        for (double val : vecA.values()) {
            normSumA += val * val;
        }
        double normA = Math.sqrt(normSumA);

        // Tính norm B
        double normSumB = 0.0;
        for (double val : vecB.values()) {
            normSumB += val * val;
        }
        double normB = Math.sqrt(normSumB);

        // Xử lý tránh chia cho 0
        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }

        double similarity = dotProduct / (normA * normB);

        // Đảm bảo không gặp NaN/Infinity và nằm trong [0.0, 1.0]
        if (Double.isNaN(similarity) || Double.isInfinite(similarity)) {
            return 0.0;
        }
        similarity = Math.max(0.0, Math.min(1.0, similarity));

        // Làm tròn 4 chữ số thập phân (ví dụ: 0.8542)
        return Math.round(similarity * 10000.0) / 10000.0;
    }
}
