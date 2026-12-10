package com.example.bookshop.recommendation;

import com.example.bookshop.controller.RecommendationController;
import com.example.bookshop.dto.response.SimilarBookResponse;
import com.example.bookshop.exception.BookNotFoundException;
import com.example.bookshop.exception.GlobalExceptionHandler;
import com.example.bookshop.service.RecommendationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class RecommendationControllerTest {

    private MockMvc mockMvc;

    @Mock
    private RecommendationService recommendationService;

    @InjectMocks
    private RecommendationController recommendationController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(recommendationController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/books/{id}/similar trả về HTTP 200 và danh sách kết quả")
    void testGetSimilarBooksSuccess() throws Exception {
        SimilarBookResponse book1 = SimilarBookResponse.builder()
                .id(2L)
                .title("Mắt Biếc")
                .similarity(0.8542)
                .build();

        when(recommendationService.getSimilarBooks(1L, 5)).thenReturn(List.of(book1));

        mockMvc.perform(get("/api/books/1/similar?limit=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Lấy danh sách sách tương tự thành công"))
                .andExpect(jsonPath("$.data[0].id").value(2))
                .andExpect(jsonPath("$.data[0].title").value("Mắt Biếc"))
                .andExpect(jsonPath("$.data[0].similarity").value(0.8542));

        verify(recommendationService, times(1)).getSimilarBooks(1L, 5);
    }

    @Test
    @DisplayName("GET /api/books/{id}/similar khi sách không tồn tại trả về HTTP 404")
    void testGetSimilarBooksNotFound() throws Exception {
        when(recommendationService.getSimilarBooks(999L, 5))
                .thenThrow(new BookNotFoundException("Không tìm thấy sách với ID: 999"));

        mockMvc.perform(get("/api/books/999/similar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Không tìm thấy sách với ID: 999"));
    }
}
