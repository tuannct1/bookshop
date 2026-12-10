package com.example.bookshop.recommendation;

import com.example.bookshop.dto.response.SimilarBookResponse;
import com.example.bookshop.entity.Author;
import com.example.bookshop.entity.Book;
import com.example.bookshop.entity.Category;
import com.example.bookshop.entity.Publisher;
import com.example.bookshop.enums.BookStatus;
import com.example.bookshop.exception.BookNotFoundException;
import com.example.bookshop.repository.BookRepository;
import com.example.bookshop.service.RecommendationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private BookRepository bookRepository;

    private VietnameseTokenizer tokenizer;
    private TfIdfProcessor tfIdfProcessor;
    private CosineSimilarityCalculator cosineSimilarityCalculator;
    private RecommendationService recommendationService;

    @BeforeEach
    void setUp() {
        tokenizer = new VietnameseTokenizer();
        tfIdfProcessor = new TfIdfProcessor();
        cosineSimilarityCalculator = new CosineSimilarityCalculator();
        recommendationService = new RecommendationService(
                bookRepository,
                tokenizer,
                tfIdfProcessor,
                cosineSimilarityCalculator
        );
    }

    private Book createMockBook(Long id, String title, String description, String categoryName, String authorName) {
        Category category = new Category();
        category.setId(10L);
        category.setName(categoryName);
        category.setDescription("Mô tả " + categoryName);

        Publisher publisher = new Publisher();
        publisher.setId(20L);
        publisher.setName("NXB Trẻ");

        Author author = new Author();
        author.setId(30L);
        author.setName(authorName);

        Book book = new Book();
        book.setId(id);
        book.setTitle(title);
        book.setDescription(description);
        book.setImageUrl("https://example.com/image.jpg");
        book.setPrice(100000.0);
        book.setQuantity(10);
        book.setPublishedYear(2020);
        book.setStatus(BookStatus.AVAILABLE);
        book.setCategory(category);
        book.setPublisher(publisher);
        book.setAuthors(Set.of(author));

        return book;
    }

    @Test
    @DisplayName("Sách không tồn tại phải ném BookNotFoundException")
    void testTargetBookNotFound() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> recommendationService.getSimilarBooks(999L, 5));
    }

    @Test
    @DisplayName("Gợi ý đúng sách tương đồng và loại bỏ chính cuốn sách đang xem")
    void testRecommendationSuccess() {
        Book book1 = createMockBook(1L, "Mắt Biếc", "Tác phẩm tuổi học trò lãng mạn của Nguyễn Nhật Ánh", "Văn học Trong Nước", "Nguyễn Nhật Ánh");
        Book book2 = createMockBook(2L, "Tôi Thấy Hoa Vàng Trên Cỏ Xanh", "Một cuốn sách cảm động về tuổi thơ của Nguyễn Nhật Ánh", "Văn học Trong Nước", "Nguyễn Nhật Ánh");
        Book book3 = createMockBook(3L, "Lập Trình Java Căn Bản", "Hướng dẫn lập trình Java từ cơ bản đến nâng cao", "Công Nghệ Thông Tin", "Phạm Văn Đồng");

        List<Book> allBooks = List.of(book1, book2, book3);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book1));
        when(bookRepository.findAllActiveBooksWithDetails()).thenReturn(allBooks);

        List<SimilarBookResponse> recommendations = recommendationService.getSimilarBooks(1L, 5);

        assertNotNull(recommendations);
        assertFalse(recommendations.isEmpty());

        // Phải gợi ý book 2 ("Tôi Thấy Hoa Vàng Trên Cỏ Xanh" - cùng tác giả và thể loại) lên hàng đầu
        assertEquals(2L, recommendations.get(0).getId());
        assertTrue(recommendations.get(0).getSimilarity() > 0.0);

        // Không được chứa chính sách 1 (đang xem)
        assertTrue(recommendations.stream().noneMatch(b -> b.getId().equals(1L)));

        // Kiểm tra thứ tự sắp xếp giảm dần theo similarity
        for (int i = 0; i < recommendations.size() - 1; i++) {
            assertTrue(recommendations.get(i).getSimilarity() >= recommendations.get(i + 1).getSimilarity());
        }
    }

    @Test
    @DisplayName("Kiểm tra tôn trọng giới hạn limit")
    void testLimitConstraint() {
        Book target = createMockBook(1L, "Khoa học vũ trụ 1", "Mô tả vũ trụ thiên văn", "Khoa học", "Carl Sagan");
        Book b2 = createMockBook(2L, "Khoa học vũ trụ 2", "Mô tả vũ trụ các vì sao", "Khoa học", "Carl Sagan");
        Book b3 = createMockBook(3L, "Khoa học vũ trụ 3", "Mô tả vũ trụ ngân hà", "Khoa học", "Carl Sagan");
        Book b4 = createMockBook(4L, "Khoa học vũ trụ 4", "Mô tả vũ trụ hố đen", "Khoa học", "Carl Sagan");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(target));
        when(bookRepository.findAllActiveBooksWithDetails()).thenReturn(List.of(target, b2, b3, b4));

        List<SimilarBookResponse> result = recommendationService.getSimilarBooks(1L, 2);

        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("Sách thiếu mô tả hoặc tác giả vẫn xử lý an toàn không lỗi")
    void testBookWithNullFields() {
        Book target = new Book();
        target.setId(1L);
        target.setTitle("Sách Không Mô Tả");
        target.setStatus(BookStatus.AVAILABLE);

        Book candidate = new Book();
        candidate.setId(2L);
        candidate.setTitle("Sách Tương Tự Không Mô Tả");
        candidate.setStatus(BookStatus.AVAILABLE);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(target));
        when(bookRepository.findAllActiveBooksWithDetails()).thenReturn(List.of(target, candidate));

        assertDoesNotThrow(() -> {
            List<SimilarBookResponse> result = recommendationService.getSimilarBooks(1L, 5);
            assertNotNull(result);
        });
    }
}
