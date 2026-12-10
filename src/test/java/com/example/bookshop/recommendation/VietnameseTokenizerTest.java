package com.example.bookshop.recommendation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VietnameseTokenizerTest {

    private VietnameseTokenizer tokenizer;

    @BeforeEach
    void setUp() {
        tokenizer = new VietnameseTokenizer();
    }

    @Test
    @DisplayName("Kiểm tra xử lý null và chuỗi rỗng")
    void testTokenizeNullOrEmpty() {
        assertTrue(tokenizer.tokenize(null).isEmpty());
        assertTrue(tokenizer.tokenize("").isEmpty());
        assertTrue(tokenizer.tokenize("   ").isEmpty());
    }

    @Test
    @DisplayName("Kiểm tra tiền xử lý, chuyển chữ thường và loại bỏ ký tự đặc biệt")
    void testTokenizeSpecialCharactersAndNormalization() {
        String text = "Harry Potter & Hòn Đá Phù Thủy! (Tập 1)...";
        List<String> tokens = tokenizer.tokenize(text);

        assertNotNull(tokens);
        assertTrue(tokens.contains("harry"));
        assertTrue(tokens.contains("potter"));
        assertTrue(tokens.contains("hòn"));
        assertTrue(tokens.contains("đá"));
        assertTrue(tokens.contains("phù"));
        assertTrue(tokens.contains("thủy"));
        // Bigram tiếng Việt
        assertTrue(tokens.contains("harry_potter"));
        assertTrue(tokens.contains("hòn_đá"));
        assertTrue(tokens.contains("phù_thủy"));
    }

    @Test
    @DisplayName("Kiểm tra lọc từ dừng (stop words)")
    void testStopWordsRemoval() {
        String text = "Một cuốn sách rất hay về khoa học và vũ trụ";
        List<String> tokens = tokenizer.tokenize(text);

        // Các từ "một", "rất", "về", "và" phải bị lọc khỏi unigram
        assertFalse(tokens.contains("rất"));
        assertFalse(tokens.contains("về"));
        assertFalse(tokens.contains("và"));

        // Các từ có ý nghĩa được giữ lại
        assertTrue(tokens.contains("sách"));
        assertTrue(tokens.contains("khoa"));
        assertTrue(tokens.contains("học"));
        assertTrue(tokens.contains("khoa_học"));
        assertTrue(tokens.contains("vũ_trụ"));
    }

    @Test
    @DisplayName("Kiểm tra buildBookDocument với trọng số các trường")
    void testBuildBookDocument() {
        String doc = tokenizer.buildBookDocument(
                "Mắt Biếc",
                "Văn học Trong Nước",
                "Tác phẩm Việt Nam",
                List.of("Nguyễn Nhật Ánh"),
                "NXB Trẻ",
                "Câu chuyện tình yêu tuổi học trò"
        );

        assertNotNull(doc);
        // Title lặp lại 3 lần
        int titleCount = (doc.length() - doc.replace("Mắt Biếc", "").length()) / "Mắt Biếc".length();
        assertEquals(3, titleCount);
        assertTrue(doc.contains("Nguyễn Nhật Ánh"));
        assertTrue(doc.contains("Văn học Trong Nước"));
        assertTrue(doc.contains("Câu chuyện tình yêu"));
    }
}
