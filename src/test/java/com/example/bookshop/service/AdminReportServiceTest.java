package com.example.bookshop.service;

import com.example.bookshop.dto.response.RevenueReportResponse;
import com.example.bookshop.repository.OrderDetailRepository;
import com.example.bookshop.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminReportServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderDetailRepository orderDetailRepository;

    @InjectMocks
    private AdminReportService adminReportService;

    @Test
    void calculatesKpisGrowthTimeSeriesCategoryPaymentAndTopBooksForDay() {
        LocalDate start = LocalDate.of(2026, 12, 1);
        LocalDate end = LocalDate.of(2026, 12, 3); // 3 days

        LocalDateTime curStart = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime curEnd = LocalDateTime.of(2026, 12, 4, 0, 0);
        LocalDateTime prevStart = LocalDateTime.of(2026, 11, 28, 0, 0);
        LocalDateTime prevEnd = curStart;

        when(orderRepository.getRevenueSummary(curStart, curEnd))
                .thenReturn(Collections.singletonList(new Object[]{300000.0, 3L}));
        when(orderRepository.getRevenueSummary(prevStart, prevEnd))
                .thenReturn(Collections.singletonList(new Object[]{200000.0, 2L}));
        when(orderRepository.getOrderCountsInPeriod(curStart, curEnd))
                .thenReturn(Collections.singletonList(new Object[]{5L, 1L}));

        when(orderRepository.getDailyTimeSeries(curStart, curEnd))
                .thenReturn(List.of(
                        new Object[]{Date.valueOf("2026-12-01"), 100000.0, 1L},
                        new Object[]{Date.valueOf("2026-12-03"), 200000.0, 2L}
                ));

        when(orderDetailRepository.getRevenueByCategory(curStart, curEnd))
                .thenReturn(List.of(
                        new Object[]{"Văn học Trong Nước", 180000.0},
                        new Object[]{"Công nghệ Thông tin", 120000.0}
                ));

        when(orderRepository.getRevenueByPaymentMethod(curStart, curEnd))
                .thenReturn(List.of(
                        new Object[]{"COD", 200000.0, 2L},
                        new Object[]{"VNPAY", 100000.0, 1L}
                ));

        when(orderDetailRepository.getTopSellingBooks(curStart, curEnd))
                .thenReturn(Collections.singletonList(
                        new Object[]{10L, "Mắt Biếc", "https://img/matbiec.jpg", 4L, 180000.0}
                ));

        RevenueReportResponse response = adminReportService.getRevenueReport(start, end, "DAY");

        assertThat(response.getTotalRevenue()).isEqualByComparingTo(new BigDecimal("300000.00"));
        assertThat(response.getRevenueGrowthPercent()).isEqualTo(50.0);
        assertThat(response.getTotalCompletedOrders()).isEqualTo(3L);
        assertThat(response.getOrdersGrowthPercent()).isEqualTo(50.0);
        assertThat(response.getAverageOrderValue()).isEqualTo(100000.0);
        assertThat(response.getCanceledOrdersCount()).isEqualTo(1L);
        assertThat(response.getCancelRatePercent()).isEqualTo(20.0);

        assertThat(response.getTimeSeries()).hasSize(3);
        assertThat(response.getTimeSeries().get(0).getLabel()).isEqualTo("01/12/2026");
        assertThat(response.getTimeSeries().get(0).getRevenue()).isEqualByComparingTo(new BigDecimal("100000.00"));
        assertThat(response.getTimeSeries().get(1).getLabel()).isEqualTo("02/12/2026");
        assertThat(response.getTimeSeries().get(1).getRevenue()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(response.getTimeSeries().get(1).getOrderCount()).isEqualTo(0L);
        assertThat(response.getTimeSeries().get(2).getLabel()).isEqualTo("03/12/2026");
        assertThat(response.getTimeSeries().get(2).getOrderCount()).isEqualTo(2L);

        assertThat(response.getRevenueByCategory()).hasSize(2);
        assertThat(response.getRevenueByCategory().get(0).getPercentage()).isEqualTo(60.0);
        assertThat(response.getRevenueByCategory().get(1).getPercentage()).isEqualTo(40.0);

        assertThat(response.getRevenueByPaymentMethod()).hasSize(2);
        assertThat(response.getRevenueByPaymentMethod().get(0).getPaymentMethod()).isEqualTo("COD");

        assertThat(response.getTopSellingBooks()).hasSize(1);
        assertThat(response.getTopSellingBooks().get(0).getBookId()).isEqualTo(10L);
        assertThat(response.getTopSellingBooks().get(0).getSoldQuantity()).isEqualTo(4L);
    }

    @Test
    void groupsByWeekAndMonthCorrectly() {
        LocalDate start = LocalDate.of(2026, 11, 25);
        LocalDate end = LocalDate.of(2026, 12, 5);
        LocalDateTime curStart = start.atStartOfDay();
        LocalDateTime curEnd = end.plusDays(1).atStartOfDay();
        LocalDateTime prevStart = start.minusDays(11).atStartOfDay();

        when(orderRepository.getRevenueSummary(curStart, curEnd))
                .thenReturn(Collections.singletonList(new Object[]{0.0, 0L}));
        when(orderRepository.getRevenueSummary(prevStart, curStart))
                .thenReturn(Collections.singletonList(new Object[]{0.0, 0L}));
        when(orderRepository.getOrderCountsInPeriod(curStart, curEnd))
                .thenReturn(Collections.singletonList(new Object[]{0L, 0L}));
        when(orderDetailRepository.getRevenueByCategory(curStart, curEnd)).thenReturn(List.of());
        when(orderRepository.getRevenueByPaymentMethod(curStart, curEnd)).thenReturn(List.of());
        when(orderDetailRepository.getTopSellingBooks(curStart, curEnd)).thenReturn(List.of());

        when(orderRepository.getWeeklyTimeSeries(eq(curStart), eq(curEnd)))
                .thenReturn(Collections.singletonList(new Object[]{202648, 150000.0, 2L}));

        RevenueReportResponse weekly = adminReportService.getRevenueReport(start, end, "week");
        assertThat(weekly.getTimeSeries()).extracting(RevenueReportResponse.TimeSeriesPoint::getLabel)
                .containsExactly("Tuần 48/2026", "Tuần 49/2026");
        assertThat(weekly.getTimeSeries().get(0).getRevenue()).isEqualByComparingTo(new BigDecimal("150000.00"));
        assertThat(weekly.getTimeSeries().get(1).getRevenue()).isEqualByComparingTo(BigDecimal.ZERO);

        when(orderRepository.getMonthlyTimeSeries(eq(curStart), eq(curEnd)))
                .thenReturn(Collections.singletonList(new Object[]{"2026-12", 500000.0, 5L}));

        RevenueReportResponse monthly = adminReportService.getRevenueReport(start, end, "MONTH");
        assertThat(monthly.getTimeSeries()).extracting(RevenueReportResponse.TimeSeriesPoint::getLabel)
                .containsExactly("11/2026", "12/2026");
        assertThat(monthly.getTimeSeries().get(1).getRevenue()).isEqualByComparingTo(new BigDecimal("500000.00"));
    }

    @Test
    void rejectsInvalidDateRangeOrGroupBy() {
        LocalDate start = LocalDate.of(2026, 12, 10);
        LocalDate end = LocalDate.of(2026, 12, 5);

        assertThatThrownBy(() -> adminReportService.getRevenueReport(start, end, "DAY"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> adminReportService.getRevenueReport(end, start, "YEAR"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
