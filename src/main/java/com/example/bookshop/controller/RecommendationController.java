package com.example.bookshop.controller;

import com.example.bookshop.dto.response.ApiResponse;
import com.example.bookshop.dto.response.SimilarBookResponse;
import com.example.bookshop.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/books")
public class RecommendationController {

    private final RecommendationService recommendationService;

    /**
     * API Gợi ý các cuốn sách tương đồng sử dụng TF-IDF và Cosine Similarity.
     *
     * @param id    ID của cuốn sách hiện tại
     * @param limit Số lượng sách gợi ý tối đa (mặc định là 5)
     * @return Danh sách sách tương tự được xếp hạng theo điểm similarity giảm dần
     */
    @GetMapping("/{id}/similar")
    public ResponseEntity<ApiResponse<List<SimilarBookResponse>>> getSimilarBooks(
            @PathVariable Long id,
            @RequestParam(defaultValue = "5") int limit) {

        List<SimilarBookResponse> similarBooks = recommendationService.getSimilarBooks(id, limit);

        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách sách tương tự thành công", similarBooks));
    }
}
