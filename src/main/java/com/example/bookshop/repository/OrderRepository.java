package com.example.bookshop.repository;

import com.example.bookshop.entity.Order;
import com.example.bookshop.enums.OrderStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;


public interface OrderRepository extends JpaRepository<Order, Long> {
    String REVENUE_RECOGNIZED_CONDITION =
            "(o.status = 'DELIVERED' OR o.payment_status = 'PAID') " +
            "AND o.status NOT IN ('CANCELED', 'PENDING', 'RETURNED')";

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Order> findByUserId(Long userId);
    Page<Order> findByUserId(Long userId, Pageable pageable);
    List<Order> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, OrderStatus status);
    @Query("SELECT o FROM Order o WHERE " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:userId IS NULL OR o.user.id = :userId)")
    Page<Order> findByFiltersForAdmin(@Param("status") OrderStatus status, 
                                      @Param("userId") Long userId, 
                                      Pageable pageable);

    @Query(value = "SELECT COALESCE(SUM(o.total_price), 0), COUNT(o.id) " +
            "FROM orders o " +
            "WHERE o.created_at >= :startDateTime AND o.created_at < :endDateTime " +
            "AND " + REVENUE_RECOGNIZED_CONDITION,
            nativeQuery = true)
    List<Object[]> getRevenueSummary(@Param("startDateTime") LocalDateTime startDateTime,
                                     @Param("endDateTime") LocalDateTime endDateTime);

    @Query(value = "SELECT COUNT(o.id), " +
            "COALESCE(SUM(CASE WHEN o.status = 'CANCELED' THEN 1 ELSE 0 END), 0) " +
            "FROM orders o " +
            "WHERE o.created_at >= :startDateTime AND o.created_at < :endDateTime",
            nativeQuery = true)
    List<Object[]> getOrderCountsInPeriod(@Param("startDateTime") LocalDateTime startDateTime,
                                          @Param("endDateTime") LocalDateTime endDateTime);

    @Query(value = "SELECT DATE(o.created_at) AS bucket, " +
            "COALESCE(SUM(o.total_price), 0) AS revenue, " +
            "COUNT(o.id) AS orderCount " +
            "FROM orders o " +
            "WHERE o.created_at >= :startDateTime AND o.created_at < :endDateTime " +
            "AND " + REVENUE_RECOGNIZED_CONDITION + " " +
            "GROUP BY DATE(o.created_at) " +
            "ORDER BY DATE(o.created_at) ASC",
            nativeQuery = true)
    List<Object[]> getDailyTimeSeries(@Param("startDateTime") LocalDateTime startDateTime,
                                      @Param("endDateTime") LocalDateTime endDateTime);

    @Query(value = "SELECT YEARWEEK(o.created_at, 1) AS bucket, " +
            "COALESCE(SUM(o.total_price), 0) AS revenue, " +
            "COUNT(o.id) AS orderCount " +
            "FROM orders o " +
            "WHERE o.created_at >= :startDateTime AND o.created_at < :endDateTime " +
            "AND " + REVENUE_RECOGNIZED_CONDITION + " " +
            "GROUP BY YEARWEEK(o.created_at, 1) " +
            "ORDER BY YEARWEEK(o.created_at, 1) ASC",
            nativeQuery = true)
    List<Object[]> getWeeklyTimeSeries(@Param("startDateTime") LocalDateTime startDateTime,
                                       @Param("endDateTime") LocalDateTime endDateTime);

    @Query(value = "SELECT DATE_FORMAT(o.created_at, '%Y-%m') AS bucket, " +
            "COALESCE(SUM(o.total_price), 0) AS revenue, " +
            "COUNT(o.id) AS orderCount " +
            "FROM orders o " +
            "WHERE o.created_at >= :startDateTime AND o.created_at < :endDateTime " +
            "AND " + REVENUE_RECOGNIZED_CONDITION + " " +
            "GROUP BY DATE_FORMAT(o.created_at, '%Y-%m') " +
            "ORDER BY DATE_FORMAT(o.created_at, '%Y-%m') ASC",
            nativeQuery = true)
    List<Object[]> getMonthlyTimeSeries(@Param("startDateTime") LocalDateTime startDateTime,
                                        @Param("endDateTime") LocalDateTime endDateTime);

    @Query(value = "SELECT o.payment_method, " +
            "COALESCE(SUM(o.total_price), 0) AS revenue, " +
            "COUNT(o.id) AS orderCount " +
            "FROM orders o " +
            "WHERE o.created_at >= :startDateTime AND o.created_at < :endDateTime " +
            "AND " + REVENUE_RECOGNIZED_CONDITION + " " +
            "GROUP BY o.payment_method " +
            "ORDER BY revenue DESC",
            nativeQuery = true)
    List<Object[]> getRevenueByPaymentMethod(@Param("startDateTime") LocalDateTime startDateTime,
                                             @Param("endDateTime") LocalDateTime endDateTime);
}