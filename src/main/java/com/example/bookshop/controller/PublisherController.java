package com.example.bookshop.controller;

import com.example.bookshop.dto.request.PublisherRequestDTO;
import com.example.bookshop.dto.response.ApiResponse;
import com.example.bookshop.dto.response.PublisherResponseDTO;
import com.example.bookshop.service.PublisherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/publishers")
@RequiredArgsConstructor
public class PublisherController {

    private final PublisherService publisherService;

    @PostMapping
    public ResponseEntity<ApiResponse<PublisherResponseDTO>> createPublisher(@RequestBody PublisherRequestDTO requestDTO) {
        PublisherResponseDTO response = publisherService.createPublisher(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo nhà xuất bản thành công", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PublisherResponseDTO>> getPublisherById(@PathVariable Long id) {
        PublisherResponseDTO response = publisherService.getPublisherById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin nhà xuất bản thành công", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PublisherResponseDTO>>> getAllPublishers() {
        List<PublisherResponseDTO> responses = publisherService.getAllPublishers();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách nhà xuất bản thành công", responses));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PublisherResponseDTO>> updatePublisher(
            @PathVariable Long id, 
            @RequestBody PublisherRequestDTO requestDTO) {
        PublisherResponseDTO response = publisherService.updatePublisher(id, requestDTO);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật nhà xuất bản thành công", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePublisher(@PathVariable Long id) {
        publisherService.deletePublisher(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa nhà xuất bản thành công", null));
    }
}