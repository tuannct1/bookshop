package com.example.bookshop.controller;

import com.example.bookshop.dto.request.AuthorRequestDTO;
import com.example.bookshop.dto.response.ApiResponse;
import com.example.bookshop.dto.response.AuthorResponseDTO;
import com.example.bookshop.service.AuthorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    @PostMapping
    public ResponseEntity<ApiResponse<AuthorResponseDTO>> createAuthor(@RequestBody AuthorRequestDTO requestDTO) {
        AuthorResponseDTO response = authorService.createAuthor(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo tác giả thành công", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AuthorResponseDTO>> getAuthorById(@PathVariable Long id) {
        AuthorResponseDTO response = authorService.getAuthorById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin tác giả thành công", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AuthorResponseDTO>>> getAllAuthors() {
        List<AuthorResponseDTO> responses = authorService.getAllAuthors();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách tác giả thành công", responses));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AuthorResponseDTO>> updateAuthor(
            @PathVariable Long id, 
            @RequestBody AuthorRequestDTO requestDTO) {
        AuthorResponseDTO response = authorService.updateAuthor(id, requestDTO);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật tác giả thành công", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAuthor(@PathVariable Long id) {
        authorService.deleteAuthor(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa tác giả thành công", null));
    }
}