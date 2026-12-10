package com.example.bookshop.service;

import com.example.bookshop.dto.response.SimilarBookResponse;
import com.example.bookshop.entity.Author;
import com.example.bookshop.entity.Book;
import com.example.bookshop.enums.BookStatus;
import com.example.bookshop.exception.BookNotFoundException;
import com.example.bookshop.recommendation.CosineSimilarityCalculator;
import com.example.bookshop.recommendation.TfIdfProcessor;
import com.example.bookshop.recommendation.VietnameseTokenizer;
import com.example.bookshop.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private static final double MIN_SIMILARITY_THRESHOLD = 0.0001;
    private static final int DEFAULT_LIMIT = 5;
    private static final int MAX_LIMIT = 50;

    private final BookRepository bookRepository;
    private final VietnameseTokenizer vietnameseTokenizer;
    private final TfIdfProcessor tfIdfProcessor;
    private final CosineSimilarityCalculator cosineSimilarityCalculator;

    /**
     * Gợi ý danh sách các cuốn sách tương tự dựa trên TF-IDF và Cosine Similarity.
     *
     * @param targetBookId ID của cuốn sách đang xem
     * @param limit        Số lượng kết quả tối đa cần lấy
     * @return Danh sách sách tương tự sắp xếp theo độ tương đồng giảm dần
     */
    @Transactional(readOnly = true)
    public List<SimilarBookResponse> getSimilarBooks(Long targetBookId, int limit) {
        // 1. Chuẩn hóa tham số limit
        int effectiveLimit = (limit <= 0) ? DEFAULT_LIMIT : Math.min(limit, MAX_LIMIT);

        // 2. Kiểm tra sách mục tiêu có tồn tại hay không
        Book targetBook = bookRepository.findById(targetBookId)
                .orElseThrow(() -> new BookNotFoundException("Không tìm thấy sách với ID: " + targetBookId));

        if (targetBook.getStatus() == BookStatus.DISCONTINUED) {
            throw new BookNotFoundException("Sách với ID: " + targetBookId + " đã ngừng phát hành hoặc bị xóa");
        }

        // 3. Lấy toàn bộ sách active trong hệ thống (sử dụng JOIN FETCH để tránh N+1 query)
        List<Book> activeBooks = bookRepository.findAllActiveBooksWithDetails();

        if (activeBooks.isEmpty()) {
            return Collections.emptyList();
        }

        // 4. Xây dựng tài liệu đại diện và tokenize cho từng cuốn sách
        Map<Long, List<String>> corpusTokensMap = new HashMap<>();
        Map<Long, Book> bookMap = new HashMap<>();

        for (Book book : activeBooks) {
            bookMap.put(book.getId(), book);
            List<String> authorNames = (book.getAuthors() != null)
                    ? book.getAuthors().stream().map(Author::getName).toList()
                    : Collections.emptyList();

            String documentText = vietnameseTokenizer.buildBookDocument(
                    book.getTitle(),
                    book.getCategory() != null ? book.getCategory().getName() : null,
                    book.getCategory() != null ? book.getCategory().getDescription() : null,
                    authorNames,
                    book.getPublisher() != null ? book.getPublisher().getName() : null,
                    book.getDescription()
            );

            List<String> tokens = vietnameseTokenizer.tokenize(documentText);
            corpusTokensMap.put(book.getId(), tokens);
        }

        // Đảm bảo targetBook có trong danh sách phân tích
        if (!corpusTokensMap.containsKey(targetBookId)) {
            bookMap.put(targetBook.getId(), targetBook);
            List<String> authorNames = (targetBook.getAuthors() != null)
                    ? targetBook.getAuthors().stream().map(Author::getName).toList()
                    : Collections.emptyList();

            String doc = vietnameseTokenizer.buildBookDocument(
                    targetBook.getTitle(),
                    targetBook.getCategory() != null ? targetBook.getCategory().getName() : null,
                    targetBook.getCategory() != null ? targetBook.getCategory().getDescription() : null,
                    authorNames,
                    targetBook.getPublisher() != null ? targetBook.getPublisher().getName() : null,
                    targetBook.getDescription()
            );
            corpusTokensMap.put(targetBookId, vietnameseTokenizer.tokenize(doc));
        }

        // 5. Tính toán các vector TF-IDF cho toàn bộ tài liệu trong corpus
        Map<Long, Map<String, Double>> tfIdfVectors = tfIdfProcessor.computeAllVectors(corpusTokensMap);

        Map<String, Double> targetVector = tfIdfVectors.get(targetBookId);
        if (targetVector == null || targetVector.isEmpty()) {
            log.info("Sách ID {} không có đủ dữ liệu từ khóa để phân tích tương đồng", targetBookId);
            return Collections.emptyList();
        }

        // 6. Tính Cosine Similarity giữa sách mục tiêu và các sách ứng viên
        List<SimilarBookResponse> candidateList = new ArrayList<>();

        for (Map.Entry<Long, Map<String, Double>> entry : tfIdfVectors.entrySet()) {
            Long candidateId = entry.getKey();

            // Loại bỏ chính cuốn sách đang xem
            if (candidateId.equals(targetBookId)) {
                continue;
            }

            Map<String, Double> candidateVector = entry.getValue();
            double similarity = cosineSimilarityCalculator.calculateSimilarity(targetVector, candidateVector);

            // Chỉ lấy các sách có độ tương đồng lớn hơn ngưỡng tối thiểu
            if (similarity >= MIN_SIMILARITY_THRESHOLD) {
                Book candidateBook = bookMap.get(candidateId);
                if (candidateBook != null) {
                    candidateList.add(mapToSimilarBookResponse(candidateBook, similarity));
                }
            }
        }

        // 7. Xếp hạng giảm dần theo similarity và cắt theo limit
        return candidateList.stream()
                .sorted(Comparator.comparingDouble(SimilarBookResponse::getSimilarity).reversed())
                .limit(effectiveLimit)
                .toList();
    }

    private SimilarBookResponse mapToSimilarBookResponse(Book book, double similarity) {
        List<String> authors = (book.getAuthors() != null)
                ? book.getAuthors().stream().map(Author::getName).toList()
                : Collections.emptyList();

        return SimilarBookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .description(book.getDescription())
                .imageUrl(book.getImageUrl())
                .price(book.getPrice())
                .quantity(book.getQuantity())
                .publishedYear(book.getPublishedYear())
                .categoryName(book.getCategory() != null ? book.getCategory().getName() : null)
                .authorNames(authors)
                .publisherName(book.getPublisher() != null ? book.getPublisher().getName() : null)
                .similarity(similarity)
                .build();
    }
}
