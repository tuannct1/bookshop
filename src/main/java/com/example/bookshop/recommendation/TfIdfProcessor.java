package com.example.bookshop.recommendation;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class TfIdfProcessor {

    /**
     * Tính Term Frequency (TF) cho một tài liệu.
     * TF(t, d) = số lần xuất hiện của t trong d / tổng số từ trong d
     */
    public Map<String, Double> computeTf(List<String> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Integer> frequencyMap = new HashMap<>();
        for (String token : tokens) {
            frequencyMap.put(token, frequencyMap.getOrDefault(token, 0) + 1);
        }

        int totalTokens = tokens.size();
        Map<String, Double> tfMap = new HashMap<>();
        for (Map.Entry<String, Integer> entry : frequencyMap.entrySet()) {
            tfMap.put(entry.getKey(), (double) entry.getValue() / totalTokens);
        }

        return tfMap;
    }

    /**
     * Tính Inverse Document Frequency (IDF) cho toàn bộ tập tài liệu (Corpus).
     * Áp dụng Smooth IDF: IDF(t) = ln((N + 1) / (DF(t) + 1)) + 1
     * để tránh chia cho 0 và luôn đảm bảo IDF dương.
     */
    public Map<String, Double> computeIdf(Collection<List<String>> corpusTokens) {
        if (corpusTokens == null || corpusTokens.isEmpty()) {
            return Collections.emptyMap();
        }

        int totalDocs = corpusTokens.size();
        Map<String, Integer> documentFrequencyMap = new HashMap<>();

        for (List<String> tokens : corpusTokens) {
            if (tokens == null || tokens.isEmpty()) {
                continue;
            }
            Set<String> uniqueTerms = new HashSet<>(tokens);
            for (String term : uniqueTerms) {
                documentFrequencyMap.put(term, documentFrequencyMap.getOrDefault(term, 0) + 1);
            }
        }

        Map<String, Double> idfMap = new HashMap<>();
        for (Map.Entry<String, Integer> entry : documentFrequencyMap.entrySet()) {
            double idf = Math.log((double) (totalDocs + 1) / (entry.getValue() + 1)) + 1.0;
            idfMap.put(entry.getKey(), idf);
        }

        return idfMap;
    }

    /**
     * Tính vector TF-IDF cho một tài liệu từ TF và IDF.
     * TF-IDF(t, d) = TF(t, d) * IDF(t)
     */
    public Map<String, Double> computeTfIdfVector(Map<String, Double> tf, Map<String, Double> idf) {
        if (tf == null || tf.isEmpty() || idf == null || idf.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Double> vector = new HashMap<>();
        for (Map.Entry<String, Double> entry : tf.entrySet()) {
            String term = entry.getKey();
            double tfVal = entry.getValue();
            double idfVal = idf.getOrDefault(term, 1.0);
            vector.put(term, tfVal * idfVal);
        }

        return vector;
    }

    /**
     * Tiện ích: Tính toàn bộ các vector TF-IDF cho một tập tài liệu có gắn định danh (ID).
     */
    public Map<Long, Map<String, Double>> computeAllVectors(Map<Long, List<String>> documentTokensMap) {
        if (documentTokensMap == null || documentTokensMap.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Double> idfMap = computeIdf(documentTokensMap.values());

        Map<Long, Map<String, Double>> vectors = new HashMap<>();
        for (Map.Entry<Long, List<String>> entry : documentTokensMap.entrySet()) {
            Map<String, Double> tf = computeTf(entry.getValue());
            Map<String, Double> tfIdfVector = computeTfIdfVector(tf, idfMap);
            vectors.put(entry.getKey(), tfIdfVector);
        }

        return vectors;
    }
}
