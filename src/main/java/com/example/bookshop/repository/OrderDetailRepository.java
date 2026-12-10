package com.example.bookshop.repository;

import com.example.bookshop.entity.OrderDetail;
import com.example.bookshop.enums.OrderStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;


public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {


    List<OrderDetail> findByOrderId(Long orderId);

    List<OrderDetail> findByBookId(Long bookId);
    boolean existsByOrderUserIdAndBookIdAndOrderStatus(Long userId, Long bookId, OrderStatus status);

    @Query(value = "SELECT COALESCE(c.name, 'Chưa phân loại') AS categoryName, " +
            "COALESCE(SUM(od.subtotal), 0) AS revenue " +
            "FROM order_details od " +
            "JOIN orders o ON od.order_id = o.id " +
            "JOIN books b ON od.book_id = b.id " +
            "LEFT JOIN categories c ON b.category_id = c.id " +
            "WHERE o.created_at >= :startDateTime AND o.created_at < :endDateTime " +
            "AND " + OrderRepository.REVENUE_RECOGNIZED_CONDITION + " " +
            "GROUP BY COALESCE(c.name, 'Chưa phân loại') " +
            "ORDER BY revenue DESC",
            nativeQuery = true)
    List<Object[]> getRevenueByCategory(@Param("startDateTime") LocalDateTime startDateTime,
                                        @Param("endDateTime") LocalDateTime endDateTime);

    @Query(value = "SELECT b.id, b.title, b.image_url, " +
            "COALESCE(SUM(od.quantity), 0) AS soldQuantity, " +
            "COALESCE(SUM(od.subtotal), 0) AS revenue " +
            "FROM order_details od " +
            "JOIN orders o ON od.order_id = o.id " +
            "JOIN books b ON od.book_id = b.id " +
            "WHERE o.created_at >= :startDateTime AND o.created_at < :endDateTime " +
            "AND " + OrderRepository.REVENUE_RECOGNIZED_CONDITION + " " +
            "GROUP BY b.id, b.title, b.image_url " +
            "ORDER BY soldQuantity DESC, revenue DESC " +
            "LIMIT 5",
            nativeQuery = true)
    List<Object[]> getTopSellingBooks(@Param("startDateTime") LocalDateTime startDateTime,
                                      @Param("endDateTime") LocalDateTime endDateTime);
}