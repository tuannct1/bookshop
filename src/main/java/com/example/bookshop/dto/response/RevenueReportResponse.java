package com.example.bookshop.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueReportResponse {

    private BigDecimal totalRevenue;
    private Double revenueGrowthPercent;
    private Long totalCompletedOrders;
    private Double ordersGrowthPercent;
    private Double averageOrderValue;
    private Long canceledOrdersCount;
    private Double cancelRatePercent;

    private List<TimeSeriesPoint> timeSeries;
    private List<CategoryRevenueItem> revenueByCategory;
    private List<PaymentRevenueItem> revenueByPaymentMethod;
    private List<TopBookItem> topSellingBooks;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeSeriesPoint {
        private String label;
        private BigDecimal revenue;
        private Long orderCount;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryRevenueItem {
        private String categoryName;
        private BigDecimal revenue;
        private Double percentage;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentRevenueItem {
        private String paymentMethod;
        private BigDecimal revenue;
        private Long orderCount;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopBookItem {
        private Long bookId;
        private String title;
        private String imageUrl;
        private Long soldQuantity;
        private BigDecimal revenue;
    }
}
