package com.example.bookshop.recommendation;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.*;

@Component
public class VietnameseTokenizer {

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "và", "của", "các", "những", "một", "trong", "với", "cho", "về", "ở", "tại",
            "là", "được", "bị", "bởi", "ra", "vào", "này", "đó", "kia", "thì", "mà", "như",
            "rất", "quá", "lắm", "đến", "từ", "theo", "nhiều", "ít", "cùng", "có", "sẽ",
            "đang", "đã", "lại", "cũng", "đều", "phải", "để", "làm", "gì", "nào", "sao",
            "ai", "ấy", "nó", "họ", "mình", "người", "nhau", "khi", "lúc", "nơi", "do",
            "vì", "nên", "tuy", "nhưng", "hoặc", "hay", "nếu", "thế", "vậy", "rồi", "lại",
            "chỉ", "qua", "lên", "xuống", "dưới", "trên", "giữa", "sau", "trước", "cuốn",
            "quyển", "tập", "bộ", "loạt"
    ));

    /**
     * Tiền xử lý và tách từ (Unigram + Bigram) tiếng Việt.
     *
     * @param text Văn bản đầu vào
     * @return Danh sách token đã tiền xử lý, lọc từ dừng và bổ sung bigram
     */
    public List<String> tokenize(String text) {
        if (text == null || text.trim().isEmpty()) {
            return Collections.emptyList();
        }

        // 1. Chuẩn hóa Unicode NFC
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFC);

        // 2. Chuyển thành chữ thường
        normalized = normalized.toLowerCase(Locale.ROOT);

        // 3. Loại bỏ thẻ HTML (nếu có trong description)
        normalized = normalized.replaceAll("<[^>]*>", " ");

        // 4. Loại bỏ ký tự đặc biệt, dấu câu; chỉ giữ lại chữ cái Unicode và số
        normalized = normalized.replaceAll("[^\\p{L}\\p{Nd}]+", " ");

        // 5. Chuẩn hóa khoảng trắng
        normalized = normalized.trim().replaceAll("\\s+", " ");

        if (normalized.isEmpty()) {
            return Collections.emptyList();
        }

        String[] rawTokens = normalized.split(" ");
        List<String> validTokens = new ArrayList<>();
        List<String> result = new ArrayList<>();

        // 6. Lọc từ đơn (Unigram)
        for (String token : rawTokens) {
            if (token.length() >= 2 && !STOP_WORDS.contains(token)) {
                validTokens.add(token);
                result.add(token);
            }
        }

        // 7. Tạo từ ghép 2 từ liên tiếp (Bigram) để bảo toàn ngữ nghĩa từ ghép tiếng Việt
        for (int i = 0; i < rawTokens.length - 1; i++) {
            String w1 = rawTokens[i];
            String w2 = rawTokens[i + 1];

            // Nếu cả 2 từ đều không rỗng và ít nhất 1 từ không phải stopword
            if (w1.length() >= 2 && w2.length() >= 2 && (!STOP_WORDS.contains(w1) || !STOP_WORDS.contains(w2))) {
                result.add(w1 + "_" + w2);
            }
        }

        return result;
    }

    /**
     * Ghép các trường thông tin của sách thành một văn bản đại diện có trọng số.
     */
    public String buildBookDocument(String title,
                                    String categoryName,
                                    String categoryDesc,
                                    List<String> authorNames,
                                    String publisherName,
                                    String description) {
        StringBuilder sb = new StringBuilder();

        // Title có trọng số cao nhất (lặp lại 3 lần)
        if (title != null && !title.isBlank()) {
            for (int i = 0; i < 3; i++) {
                sb.append(title).append(" ");
            }
        }

        // Tác giả có trọng số cao (lặp lại 2 lần)
        if (authorNames != null && !authorNames.isEmpty()) {
            for (String author : authorNames) {
                if (author != null && !author.isBlank()) {
                    sb.append(author).append(" ").append(author).append(" ");
                }
            }
        }

        // Danh mục (lặp lại 2 lần)
        if (categoryName != null && !categoryName.isBlank()) {
            sb.append(categoryName).append(" ").append(categoryName).append(" ");
        }

        // Mô tả danh mục (1 lần)
        if (categoryDesc != null && !categoryDesc.isBlank()) {
            sb.append(categoryDesc).append(" ");
        }

        // Nhà xuất bản (1 lần)
        if (publisherName != null && !publisherName.isBlank()) {
            sb.append(publisherName).append(" ");
        }

        // Mô tả nội dung sách (1 lần)
        if (description != null && !description.isBlank()) {
            sb.append(description).append(" ");
        }

        return sb.toString().trim();
    }
}
