package com.smartshop.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsDTO {

    @JsonProperty("total_users")
    private Long totalUsers;

    @JsonProperty("total_orders")
    private Long totalOrders;

    @JsonProperty("total_revenue")
    private BigDecimal totalRevenue;

    @JsonProperty("monthly_sales")
    private List<MonthlySalesDTO> monthlySales;

    @JsonProperty("most_popular_products")
    private List<PopularProductDTO> mostPopularProducts;

    @JsonProperty("low_stock_products")
    private List<LowStockProductDTO> lowStockProducts;

    @JsonProperty("average_order_value")
    private BigDecimal averageOrderValue;
}

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
class MonthlySalesDTO {
    private String month;
    private BigDecimal revenue;
    private Long orderCount;
}

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
class PopularProductDTO {
    private Long productId;
    private String productName;
    private Long totalSold;
    private BigDecimal totalRevenue;
}

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
class LowStockProductDTO {
    private Long productId;
    private String productName;
    private Integer currentStock;
    private Integer threshold;
}

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockPredictionDTO {
    private Long productId;
    private String productName;
    private Integer currentStock;
    private Integer predictedStock;
    private Double predictionAccuracy;
    private String recommendation;
}