package com.example.bookshop.controller;

import com.example.bookshop.dto.response.RevenueReportResponse;
import com.example.bookshop.exception.GlobalExceptionHandler;
import com.example.bookshop.service.AdminReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AdminReportControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AdminReportService adminReportService;

    @InjectMocks
    private AdminReportController adminReportController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(adminReportController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void returnsRevenueReportWithDefaultAndExplicitParams() throws Exception {
        RevenueReportResponse payload = RevenueReportResponse.builder()
                .totalRevenue(new BigDecimal("1500000.00"))
                .revenueGrowthPercent(25.0)
                .totalCompletedOrders(10L)
                .ordersGrowthPercent(11.11)
                .averageOrderValue(150000.0)
                .canceledOrdersCount(1L)
                .cancelRatePercent(9.09)
                .timeSeries(List.of())
                .revenueByCategory(List.of())
                .revenueByPaymentMethod(List.of())
                .topSellingBooks(List.of())
                .build();

        LocalDate start = LocalDate.of(2026, 11, 1);
        LocalDate end = LocalDate.of(2026, 11, 30);

        when(adminReportService.getRevenueReport(start, end, "WEEK")).thenReturn(payload);

        mockMvc.perform(get("/api/admin/reports/revenue")
                        .param("startDate", "2026-11-01")
                        .param("endDate", "2026-11-30")
                        .param("groupBy", "WEEK"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalRevenue").value(1500000.00))
                .andExpect(jsonPath("$.data.revenueGrowthPercent").value(25.0))
                .andExpect(jsonPath("$.data.totalCompletedOrders").value(10))
                .andExpect(jsonPath("$.data.averageOrderValue").value(150000.0))
                .andExpect(jsonPath("$.data.canceledOrdersCount").value(1))
                .andExpect(jsonPath("$.data.cancelRatePercent").value(9.09));

        verify(adminReportService).getRevenueReport(start, end, "WEEK");
    }

    @Test
    void returnsBadRequestWhenServiceRejectsInput() throws Exception {
        when(adminReportService.getRevenueReport(null, null, "INVALID"))
                .thenThrow(new IllegalArgumentException("groupBy chỉ hỗ trợ DAY, WEEK hoặc MONTH."));

        mockMvc.perform(get("/api/admin/reports/revenue")
                        .param("groupBy", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("groupBy chỉ hỗ trợ DAY, WEEK hoặc MONTH."));
    }
}
