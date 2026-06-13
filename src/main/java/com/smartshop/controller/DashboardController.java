package com.smartshop.controller;

import com.smartshop.dto.AnalyticsDTO;
import com.smartshop.dto.MonthlySalesDTO;
import com.smartshop.dto.PopularProductDTO;
import com.smartshop.dto.StockPredictionDTO;
import com.smartshop.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics & Dashboard", description = "Analytics and Dashboard Management API")
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "Bearer Authentication")
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "Get dashboard statistics", description = "Retrieve comprehensive dashboard statistics including total revenue, orders, users, and more")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dashboard statistics retrieved successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = AnalyticsDTO.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required")
    })
    @GetMapping("/stats")
    public ResponseEntity<AnalyticsDTO> getDashboardStats() {
        log.info("Get dashboard statistics request");
        AnalyticsDTO stats = dashboardService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }

    @Operation(summary = "Get monthly sales data", description = "Retrieve monthly sales statistics for the last 6 months")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Monthly sales data retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required")
    })
    @GetMapping("/monthly-sales")
    public ResponseEntity<List<MonthlySalesDTO>> getMonthlySales() {
        log.info("Get monthly sales request");
        AnalyticsDTO stats = dashboardService.getDashboardStats();
        return ResponseEntity.ok(stats.getMonthlySales());
    }

    @Operation(summary = "Get top selling products", description = "Retrieve the top 10 best selling products")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Top products retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required")
    })
    @GetMapping("/top-products")
    public ResponseEntity<List<PopularProductDTO>> getTopProducts() {
        log.info("Get top products request");
        AnalyticsDTO stats = dashboardService.getDashboardStats();
        return ResponseEntity.ok(stats.getMostPopularProducts());
    }

    @Operation(summary = "Get low stock products", description = "Retrieve products with low stock that need reordering")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Low stock products retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required")
    })
    @GetMapping("/low-stock")
    public ResponseEntity<List<Object>> getLowStockProducts() {
        log.info("Get low stock products request");
        AnalyticsDTO stats = dashboardService.getDashboardStats();
        return ResponseEntity.ok((List<Object>) (List<?>) stats.getLowStockProducts());
    }

    @Operation(summary = "Get stock predictions", description = "Retrieve AI-powered stock predictions for all products")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stock predictions retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required")
    })
    @GetMapping("/predict-stock")
    public ResponseEntity<List<StockPredictionDTO>> getStockPredictions() {
        log.info("Get stock predictions request");
        List<StockPredictionDTO> predictions = dashboardService.getStockPredictions();
        return ResponseEntity.ok(predictions);
    }

    @Operation(summary = "Export sales data", description = "Export sales data for Python ML model processing")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sales data exported successfully"),
            @ApiResponse(responseCode = "403", description = "Forbidden - ADMIN role required")
    })
    @GetMapping("/export-sales-data")
    public ResponseEntity<String> exportSalesData() {
        log.info("Export sales data request");
        dashboardService.exportSalesData();
        return ResponseEntity.ok("Sales data exported successfully");
    }
}
