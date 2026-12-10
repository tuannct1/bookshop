package com.example.bookshop.service;

import com.example.bookshop.dto.response.RevenueReportResponse;
import com.example.bookshop.dto.response.RevenueReportResponse.CategoryRevenueItem;
import com.example.bookshop.dto.response.RevenueReportResponse.PaymentRevenueItem;
import com.example.bookshop.dto.response.RevenueReportResponse.TimeSeriesPoint;
import com.example.bookshop.dto.response.RevenueReportResponse.TopBookItem;
import com.example.bookshop.repository.OrderDetailRepository;
import com.example.bookshop.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminReportService {

    private static final DateTimeFormatter DAY_LABEL_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MONTH_KEY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter MONTH_LABEL_FORMATTER = DateTimeFormatter.ofPattern("MM/yyyy");

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;

    @Transactional(readOnly = true)
    public RevenueReportResponse getRevenueReport(LocalDate startDate, LocalDate endDate, String groupBy) {
        LocalDate effectiveEnd = (endDate != null) ? endDate : LocalDate.now();
        LocalDate effectiveStart = (startDate != null) ? startDate : effectiveEnd.minusDays(30);

        if (effectiveStart.isAfter(effectiveEnd)) {
            throw new IllegalArgumentException("Ngày bắt đầu không được lớn hơn ngày kết thúc.");
        }

        String normalizedGroupBy = (groupBy == null || groupBy.isBlank())
                ? "DAY"
                : groupBy.trim().toUpperCase(Locale.ROOT);
        if (!Set.of("DAY", "WEEK", "MONTH").contains(normalizedGroupBy)) {
            throw new IllegalArgumentException("groupBy chỉ hỗ trợ DAY, WEEK hoặc MONTH.");
        }

        long periodDays = ChronoUnit.DAYS.between(effectiveStart, effectiveEnd) + 1;
        LocalDateTime currentStart = effectiveStart.atStartOfDay();
        LocalDateTime currentEndExclusive = effectiveEnd.plusDays(1).atStartOfDay();
        LocalDateTime previousStart = effectiveStart.minusDays(periodDays).atStartOfDay();
        LocalDateTime previousEndExclusive = currentStart;

        SummaryStats currentStats = extractSummary(orderRepository.getRevenueSummary(currentStart, currentEndExclusive));
        SummaryStats previousStats = extractSummary(orderRepository.getRevenueSummary(previousStart, previousEndExclusive));

        OrderCountStats countStats = extractOrderCounts(orderRepository.getOrderCountsInPeriod(currentStart, currentEndExclusive));

        double revenueGrowthPercent = calculateGrowthPercent(
                currentStats.revenue().doubleValue(),
                previousStats.revenue().doubleValue());
        double ordersGrowthPercent = calculateGrowthPercent(
                currentStats.orderCount().doubleValue(),
                previousStats.orderCount().doubleValue());
        double averageOrderValue = currentStats.orderCount() > 0
                ? round2(currentStats.revenue().doubleValue() / currentStats.orderCount())
                : 0.0;
        double cancelRatePercent = countStats.totalOrders() > 0
                ? round2((countStats.canceledOrders() * 100.0) / countStats.totalOrders())
                : 0.0;

        List<TimeSeriesPoint> timeSeries = buildTimeSeries(effectiveStart, effectiveEnd, normalizedGroupBy, currentStart, currentEndExclusive);
        List<CategoryRevenueItem> revenueByCategory = buildCategoryRevenue(currentStart, currentEndExclusive);
        List<PaymentRevenueItem> revenueByPaymentMethod = buildPaymentRevenue(currentStart, currentEndExclusive);
        List<TopBookItem> topSellingBooks = buildTopSellingBooks(currentStart, currentEndExclusive);

        return RevenueReportResponse.builder()
                .totalRevenue(currentStats.revenue())
                .revenueGrowthPercent(revenueGrowthPercent)
                .totalCompletedOrders(currentStats.orderCount())
                .ordersGrowthPercent(ordersGrowthPercent)
                .averageOrderValue(averageOrderValue)
                .canceledOrdersCount(countStats.canceledOrders())
                .cancelRatePercent(cancelRatePercent)
                .timeSeries(timeSeries)
                .revenueByCategory(revenueByCategory)
                .revenueByPaymentMethod(revenueByPaymentMethod)
                .topSellingBooks(topSellingBooks)
                .build();
    }

    private List<TimeSeriesPoint> buildTimeSeries(LocalDate startDate,
                                                  LocalDate endDate,
                                                  String groupBy,
                                                  LocalDateTime startDateTime,
                                                  LocalDateTime endDateTime) {
        List<Object[]> rawRows = switch (groupBy) {
            case "WEEK" -> orderRepository.getWeeklyTimeSeries(startDateTime, endDateTime);
            case "MONTH" -> orderRepository.getMonthlyTimeSeries(startDateTime, endDateTime);
            default -> orderRepository.getDailyTimeSeries(startDateTime, endDateTime);
        };

        Map<String, SummaryStats> statsByBucket = new HashMap<>();
        for (Object[] row : rawRows) {
            if (row == null || row.length < 3 || row[0] == null) {
                continue;
            }
            String bucketKey = normalizeBucketKey(row[0], groupBy);
            BigDecimal revenue = toMoney(row[1]);
            Long orderCount = toLong(row[2]);
            statsByBucket.put(bucketKey, new SummaryStats(revenue, orderCount));
        }

        return switch (groupBy) {
            case "WEEK" -> fillWeeklyBuckets(startDate, endDate, statsByBucket);
            case "MONTH" -> fillMonthlyBuckets(startDate, endDate, statsByBucket);
            default -> fillDailyBuckets(startDate, endDate, statsByBucket);
        };
    }

    private List<TimeSeriesPoint> fillDailyBuckets(LocalDate startDate,
                                                   LocalDate endDate,
                                                   Map<String, SummaryStats> statsByBucket) {
        List<TimeSeriesPoint> points = new ArrayList<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            String key = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
            SummaryStats stats = statsByBucket.getOrDefault(key, SummaryStats.ZERO);
            points.add(TimeSeriesPoint.builder()
                    .label(date.format(DAY_LABEL_FORMATTER))
                    .revenue(stats.revenue())
                    .orderCount(stats.orderCount())
                    .build());
        }
        return points;
    }

    private List<TimeSeriesPoint> fillWeeklyBuckets(LocalDate startDate,
                                                    LocalDate endDate,
                                                    Map<String, SummaryStats> statsByBucket) {
        Map<String, TimeSeriesPoint> ordered = new LinkedHashMap<>();
        LocalDate cursor = startDate;
        while (!cursor.isAfter(endDate)) {
            addWeekBucket(cursor, statsByBucket, ordered);
            cursor = cursor.plusWeeks(1);
        }
        addWeekBucket(endDate, statsByBucket, ordered);
        return new ArrayList<>(ordered.values());
    }

    private void addWeekBucket(LocalDate date,
                               Map<String, SummaryStats> statsByBucket,
                               Map<String, TimeSeriesPoint> ordered) {
        int isoYear = date.get(WeekFields.ISO.weekBasedYear());
        int isoWeek = date.get(WeekFields.ISO.weekOfWeekBasedYear());
        String key = String.format("%d%02d", isoYear, isoWeek);
        if (!ordered.containsKey(key)) {
            SummaryStats stats = statsByBucket.getOrDefault(key, SummaryStats.ZERO);
            ordered.put(key, TimeSeriesPoint.builder()
                    .label(String.format("Tuần %02d/%d", isoWeek, isoYear))
                    .revenue(stats.revenue())
                    .orderCount(stats.orderCount())
                    .build());
        }
    }

    private List<TimeSeriesPoint> fillMonthlyBuckets(LocalDate startDate,
                                                     LocalDate endDate,
                                                     Map<String, SummaryStats> statsByBucket) {
        List<TimeSeriesPoint> points = new ArrayList<>();
        YearMonth startYm = YearMonth.from(startDate);
        YearMonth endYm = YearMonth.from(endDate);
        for (YearMonth ym = startYm; !ym.isAfter(endYm); ym = ym.plusMonths(1)) {
            String key = ym.format(MONTH_KEY_FORMATTER);
            SummaryStats stats = statsByBucket.getOrDefault(key, SummaryStats.ZERO);
            points.add(TimeSeriesPoint.builder()
                    .label(ym.format(MONTH_LABEL_FORMATTER))
                    .revenue(stats.revenue())
                    .orderCount(stats.orderCount())
                    .build());
        }
        return points;
    }

    private List<CategoryRevenueItem> buildCategoryRevenue(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        List<Object[]> rows = orderDetailRepository.getRevenueByCategory(startDateTime, endDateTime);
        List<CategoryRevenueItem> items = new ArrayList<>();
        double totalCategoryRevenue = 0.0;

        for (Object[] row : rows) {
            if (row == null || row.length < 2) {
                continue;
            }
            BigDecimal revenue = toMoney(row[1]);
            totalCategoryRevenue += revenue.doubleValue();
            items.add(CategoryRevenueItem.builder()
                    .categoryName(row[0] != null ? row[0].toString() : "Chưa phân loại")
                    .revenue(revenue)
                    .percentage(0.0)
                    .build());
        }

        if (totalCategoryRevenue > 0) {
            for (CategoryRevenueItem item : items) {
                double pct = round2((item.getRevenue().doubleValue() * 100.0) / totalCategoryRevenue);
                item.setPercentage(pct);
            }
        }
        return items;
    }

    private List<PaymentRevenueItem> buildPaymentRevenue(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        List<Object[]> rows = orderRepository.getRevenueByPaymentMethod(startDateTime, endDateTime);
        List<PaymentRevenueItem> items = new ArrayList<>();
        for (Object[] row : rows) {
            if (row == null || row.length < 3) {
                continue;
            }
            items.add(PaymentRevenueItem.builder()
                    .paymentMethod(row[0] != null ? row[0].toString() : "UNKNOWN")
                    .revenue(toMoney(row[1]))
                    .orderCount(toLong(row[2]))
                    .build());
        }
        return items;
    }

    private List<TopBookItem> buildTopSellingBooks(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        List<Object[]> rows = orderDetailRepository.getTopSellingBooks(startDateTime, endDateTime);
        List<TopBookItem> items = new ArrayList<>();
        for (Object[] row : rows) {
            if (row == null || row.length < 5) {
                continue;
            }
            items.add(TopBookItem.builder()
                    .bookId(toLong(row[0]))
                    .title(row[1] != null ? row[1].toString() : "")
                    .imageUrl(row[2] != null ? row[2].toString() : null)
                    .soldQuantity(toLong(row[3]))
                    .revenue(toMoney(row[4]))
                    .build());
        }
        return items;
    }

    private String normalizeBucketKey(Object rawBucket, String groupBy) {
        if ("DAY".equals(groupBy)) {
            if (rawBucket instanceof Date sqlDate) {
                return sqlDate.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
            }
            if (rawBucket instanceof LocalDate localDate) {
                return localDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
            }
            String text = rawBucket.toString().trim();
            return text.length() >= 10 ? text.substring(0, 10) : text;
        }
        return rawBucket.toString().trim();
    }

    private SummaryStats extractSummary(List<Object[]> rows) {
        if (rows == null || rows.isEmpty() || rows.get(0) == null) {
            return SummaryStats.ZERO;
        }
        Object[] row = rows.get(0);
        return new SummaryStats(toMoney(row[0]), toLong(row[1]));
    }

    private OrderCountStats extractOrderCounts(List<Object[]> rows) {
        if (rows == null || rows.isEmpty() || rows.get(0) == null) {
            return new OrderCountStats(0L, 0L);
        }
        Object[] row = rows.get(0);
        return new OrderCountStats(toLong(row[0]), toLong(row[1]));
    }

    private BigDecimal toMoney(Object value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (value instanceof BigDecimal bd) {
            return bd.setScale(2, RoundingMode.HALF_UP);
        }
        if (value instanceof Number num) {
            return BigDecimal.valueOf(num.doubleValue()).setScale(2, RoundingMode.HALF_UP);
        }
        return new BigDecimal(value.toString()).setScale(2, RoundingMode.HALF_UP);
    }

    private Long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number num) {
            return num.longValue();
        }
        return Long.parseLong(value.toString());
    }

    private double calculateGrowthPercent(double current, double previous) {
        if (previous <= 0.0) {
            return current > 0.0 ? 100.0 : 0.0;
        }
        return round2(((current - previous) / previous) * 100.0);
    }

    private double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private record SummaryStats(BigDecimal revenue, Long orderCount) {
        static final SummaryStats ZERO = new SummaryStats(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), 0L);
    }

    private record OrderCountStats(Long totalOrders, Long canceledOrders) {
    }
}
