package com.example.bookshop.recommendation;

import java.util.*;

public class RecommendationAlgorithmVerifier {

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("BẮT ĐẦU KIỂM THỬ THUẬT TOÁN GỢI Ý SÁCH (TF-IDF + COSINE SIMILARITY)");
        System.out.println("================================================================================");

        VietnameseTokenizer tokenizer = new VietnameseTokenizer();
        TfIdfProcessor tfIdfProcessor = new TfIdfProcessor();
        CosineSimilarityCalculator cosineCalculator = new CosineSimilarityCalculator();

        int passed = 0;
        int failed = 0;

        // TEST 1: Xử lý dữ liệu null hoặc rỗng
        try {
            System.out.print("[TEST 1] Xử lý dữ liệu null và rỗng: ");
            List<String> tokensNull = tokenizer.tokenize(null);
            List<String> tokensEmpty = tokenizer.tokenize("   ");
            Map<String, Double> tfNull = tfIdfProcessor.computeTf(tokensNull);
            Map<String, Double> idfNull = tfIdfProcessor.computeIdf(List.of());
            double simNull = cosineCalculator.calculateSimilarity(Map.of(), Map.of());

            if (tokensNull.isEmpty() && tokensEmpty.isEmpty() && tfNull.isEmpty() && idfNull.isEmpty() && simNull == 0.0) {
                System.out.println("PASSED");
                passed++;
            } else {
                System.out.println("FAILED");
                failed++;
            }
        } catch (Exception e) {
            System.out.println("FAILED với exception: " + e.getMessage());
            failed++;
        }

        // TEST 2: Tiền xử lý tiếng Việt, từ ghép và lọc stop words
        try {
            System.out.print("[TEST 2] Tách từ tiếng Việt, từ ghép và lọc stop words: ");
            String text = "Harry Potter và Hòn đá Phù thủy. Một cuốn sách rất hay về thế giới phép thuật!";
            List<String> tokens = tokenizer.tokenize(text);

            boolean hasBigram1 = tokens.contains("harry_potter");
            boolean hasBigram2 = tokens.contains("hòn_đá");
            boolean hasBigram3 = tokens.contains("phù_thủy");
            boolean hasBigram4 = tokens.contains("phép_thuật");
            boolean stopwordRemoved = !tokens.contains("rất") && !tokens.contains("và") && !tokens.contains("về");

            if (hasBigram1 && hasBigram2 && hasBigram3 && hasBigram4 && stopwordRemoved) {
                System.out.println("PASSED (Bắt được cụm từ: harry_potter, hòn_đá, phù_thủy, phép_thuật; đã lọc stop words)");
                passed++;
            } else {
                System.out.println("FAILED");
                failed++;
            }
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
            failed++;
        }

        // TEST 3: Thuật toán TF-IDF (Term Frequency & Inverse Document Frequency)
        try {
            System.out.print("[TEST 3] Kiểm tra tính đúng đắn của TF-IDF: ");
            List<String> docA = List.of("java", "spring", "microservice");
            List<String> docB = List.of("java", "database", "mysql");
            List<String> docC = List.of("python", "machine_learning", "ai");

            Map<String, Double> idf = tfIdfProcessor.computeIdf(List.of(docA, docB, docC));
            // "java" xuất hiện ở 2 doc => IDF thấp hơn "microservice" chỉ xuất hiện ở 1 doc
            boolean idfCorrect = idf.get("microservice") > idf.get("java");

            Map<String, Double> vecA = tfIdfProcessor.computeTfIdfVector(tfIdfProcessor.computeTf(docA), idf);
            Map<String, Double> vecB = tfIdfProcessor.computeTfIdfVector(tfIdfProcessor.computeTf(docB), idf);
            Map<String, Double> vecC = tfIdfProcessor.computeTfIdfVector(tfIdfProcessor.computeTf(docC), idf);

            double simAB = cosineCalculator.calculateSimilarity(vecA, vecB);
            double simAC = cosineCalculator.calculateSimilarity(vecA, vecC);

            // Doc A và Doc B cùng nói về Java -> sim > 0
            // Doc A và Doc C không có từ chung -> sim == 0
            if (idfCorrect && simAB > 0.0 && simAC == 0.0) {
                System.out.println("PASSED (simAB=" + simAB + " > 0, simAC=" + simAC + " == 0)");
                passed++;
            } else {
                System.out.println("FAILED");
                failed++;
            }
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
            failed++;
        }

        // TEST 4: Cosine Similarity chống chia cho 0 và tính đồng nhất (1.0)
        try {
            System.out.print("[TEST 4] Cosine Similarity đồng nhất (1.0) và chống chia cho 0: ");
            Map<String, Double> vecX = Map.of("van_hoc", 0.8, "nguyen_nhat_anh", 0.9);
            Map<String, Double> vecEmpty = Collections.emptyMap();

            double simSelf = cosineCalculator.calculateSimilarity(vecX, vecX);
            double simZero = cosineCalculator.calculateSimilarity(vecX, vecEmpty);

            if (Math.abs(simSelf - 1.0) < 0.0001 && simZero == 0.0) {
                System.out.println("PASSED (simSelf = " + simSelf + ", simZero = " + simZero + ")");
                passed++;
            } else {
                System.out.println("FAILED");
                failed++;
            }
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
            failed++;
        }

        // TEST 5: Mô phỏng toàn diện thư viện sách thực tế (Content-Based Recommendation Simulation)
        try {
            System.out.println("\n[TEST 5] Mô phỏng gợi ý sách trên tập dữ liệu thực tế:");

            // Tạo các cuốn sách giả lập thực tế:
            // Sách 1: Mắt Biếc (Nguyễn Nhật Ánh, Văn học Trong Nước, tuổi học trò, tình yêu)
            // Sách 2: Tôi Thấy Hoa Vàng Trên Cỏ Xanh (Nguyễn Nhật Ánh, Văn học Trong Nước, tuổi thơ, quê hương)
            // Sách 3: Harry Potter và Chiếc cốc lửa (J.K. Rowling, Văn học Nước Ngoài, phép thuật, phù thủy)
            // Sách 4: Harry Potter và Hoàng tử lai (J.K. Rowling, Văn học Nước Ngoài, phép thuật, phù thủy)
            // Sách 5: Vũ trụ trong vỏ hạt dẻ (Stephen Hawking, Khoa học, vật lý thiên văn, vũ trụ)
            // Sách 6: Cuộc Phiêu Lưu Của Dế Mèn (Tô Hoài, Văn học Thiếu Nhi, tuổi thơ đồng quê)

            Map<Long, String> rawDocs = new HashMap<>();
            rawDocs.put(1L, tokenizer.buildBookDocument(
                    "Mắt Biếc", "Văn học Trong Nước", "Tác phẩm Việt Nam",
                    List.of("Nguyễn Nhật Ánh"), "NXB Trẻ",
                    "Một trong những tác phẩm nổi tiếng nhất của nhà văn Nguyễn Nhật Ánh về tuổi học trò tình yêu"
            ));

            rawDocs.put(2L, tokenizer.buildBookDocument(
                    "Tôi Thấy Hoa Vàng Trên Cỏ Xanh", "Văn học Trong Nước", "Tác phẩm Việt Nam",
                    List.of("Nguyễn Nhật Ánh"), "NXB Trẻ",
                    "Câu chuyện cảm động về tuổi thơ nghèo khó nông thôn của tác giả Nguyễn Nhật Ánh"
            ));

            rawDocs.put(3L, tokenizer.buildBookDocument(
                    "Harry Potter và Chiếc Cốc Lửa", "Văn học Nước Ngoài", "Truyện giả tưởng",
                    List.of("J.K. Rowling"), "NXB Kim Đồng",
                    "Cuộc phiêu lưu phép thuật phù thủy tại trường Hogwarts"
            ));

            rawDocs.put(4L, tokenizer.buildBookDocument(
                    "Harry Potter và Hoàng Tử Lai", "Văn học Nước Ngoài", "Truyện giả tưởng",
                    List.of("J.K. Rowling"), "NXB Kim Đồng",
                    "Hành trình khám phá bí mật chúa tể hắc ám của phù thủy Harry Potter"
            ));

            rawDocs.put(5L, tokenizer.buildBookDocument(
                    "Vũ Trụ Trong Vỏ Hạt Dẻ", "Khoa học - Viễn tưởng", "Khám phá vũ trụ",
                    List.of("Stephen Hawking"), "NXB Trẻ",
                    "Khám phá nguồn gốc vũ trụ vật lý lượng tử và không thời gian"
            ));

            rawDocs.put(6L, tokenizer.buildBookDocument(
                    "Dế Mèn Phiêu Lưu Ký", "Văn học Thiếu Nhi", "Truyện đồng quê",
                    List.of("Tô Hoài"), "NXB Kim Đồng",
                    "Bài học đường đời đầu tiên của chú dế mèn tuổi thơ đồng quê"
            ));

            Map<Long, List<String>> tokenizedDocs = new HashMap<>();
            for (Map.Entry<Long, String> entry : rawDocs.entrySet()) {
                tokenizedDocs.put(entry.getKey(), tokenizer.tokenize(entry.getValue()));
            }

            Map<Long, Map<String, Double>> vectors = tfIdfProcessor.computeAllVectors(tokenizedDocs);

            // Gợi ý cho Sách 1: Mắt Biếc
            Long targetId = 1L;
            Map<String, Double> targetVec = vectors.get(targetId);

            List<Map.Entry<Long, Double>> scores = new ArrayList<>();
            for (Map.Entry<Long, Map<String, Double>> entry : vectors.entrySet()) {
                if (entry.getKey().equals(targetId)) continue; // Loại bỏ chính nó
                double sim = cosineCalculator.calculateSimilarity(targetVec, entry.getValue());
                scores.add(Map.entry(entry.getKey(), sim));
            }
            scores.sort(Map.Entry.<Long, Double>comparingByValue().reversed());

            System.out.println("-> Kết quả gợi ý cho sách [ID 1: Mắt Biếc]:");
            for (Map.Entry<Long, Double> sc : scores) {
                System.out.printf("   + Sách ID %d: similarity = %.4f%n", sc.getKey(), sc.getValue());
            }

            // Kiểm tra: Sách ID 2 ("Tôi Thấy Hoa Vàng Trên Cỏ Xanh" - cùng tác giả Nguyễn Nhật Ánh & Văn học Trong Nước) phải đứng đầu
            Long top1Id = scores.get(0).getKey();
            Double top1Sim = scores.get(0).getValue();

            if (top1Id == 2L && top1Sim > 0.3) {
                System.out.println("-> KIỂM TRA TOP 1: PASSED (Sách ID 2 xếp đầu với similarity = " + top1Sim + ")");
                passed++;
            } else {
                System.out.println("-> KIỂM TRA TOP 1: FAILED");
                failed++;
            }

            // Gợi ý cho Sách 3: Harry Potter và Chiếc Cốc Lửa
            Long targetHp = 3L;
            Map<String, Double> targetHpVec = vectors.get(targetHp);
            List<Map.Entry<Long, Double>> hpScores = new ArrayList<>();
            for (Map.Entry<Long, Map<String, Double>> entry : vectors.entrySet()) {
                if (entry.getKey().equals(targetHp)) continue;
                double sim = cosineCalculator.calculateSimilarity(targetHpVec, entry.getValue());
                hpScores.add(Map.entry(entry.getKey(), sim));
            }
            hpScores.sort(Map.Entry.<Long, Double>comparingByValue().reversed());

            System.out.println("\n-> Kết quả gợi ý cho sách [ID 3: Harry Potter và Chiếc Cốc Lửa]:");
            for (Map.Entry<Long, Double> sc : hpScores) {
                System.out.printf("   + Sách ID %d: similarity = %.4f%n", sc.getKey(), sc.getValue());
            }

            // Sách ID 4 (Harry Potter và Hoàng Tử Lai) phải đứng đầu
            if (hpScores.get(0).getKey() == 4L && hpScores.get(0).getValue() > 0.4) {
                System.out.println("-> KIỂM TRA TOP 1 HARRY POTTER: PASSED (Sách ID 4 xếp đầu với similarity = " + hpScores.get(0).getValue() + ")");
                passed++;
            } else {
                System.out.println("-> KIỂM TRA TOP 1 HARRY POTTER: FAILED");
                failed++;
            }

        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
            e.printStackTrace();
            failed++;
        }

        System.out.println("\n================================================================================");
        System.out.printf("TỔNG KẾT: %d PASSED, %d FAILED%n", passed, failed);
        System.out.println("================================================================================");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
