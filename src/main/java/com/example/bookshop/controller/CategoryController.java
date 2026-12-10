package com.example.bookshop.controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.bookshop.dto.request.CategoryRequest;
import com.example.bookshop.dto.response.ApiResponse;
import com.example.bookshop.dto.response.CategoryResponse;
import com.example.bookshop.service.CategoryService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/api/categories")
public class CategoryController {

   private final CategoryService categoryService;

   public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getCategories() {
        List<CategoryResponse> categoryResponses = categoryService.getCategories();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách danh mục thành công", categoryResponses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategory(@PathVariable Long id) {
        CategoryResponse categoryResponse = categoryService.getCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin danh mục thành công", categoryResponse));
    }   
    
    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse categoryResponse = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo danh mục thành công", categoryResponse));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(@PathVariable Long id,@Valid @RequestBody CategoryRequest request) {  
        CategoryResponse categoryResponse = categoryService.updateCategory(id, request);   
         return ResponseEntity.ok(ApiResponse.success("Cập nhật danh mục thành công", categoryResponse));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted successfully", null));
    }
    
}
