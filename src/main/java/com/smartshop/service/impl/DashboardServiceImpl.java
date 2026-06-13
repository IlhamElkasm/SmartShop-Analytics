package com.smartshop.service.impl;

import com.smartshop.dto.*;
import com.smartshop.entity.Order;
import com.smartshop.entity.OrderItem;
import com.smartshop.entity.Product;
import com.smartshop.repository.*;
import com.smartshop.service.DashboardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SalesHistoryRepository salesHistoryRepository;

    @Override
    public AnalyticsDTO getDashboardStats() {
        log.info("Fetching dashboard statistics");

        Long totalUsers = userRepository.count();
        Long totalOrders = orderRepository.getTotalOrderCount();
        BigDecimal totalRevenue = orderRepository.getTotalRevenue() != null ? 
                orderRepository.getTotalRevenue() : BigDecimal.ZERO;
        BigDecimal averageOrderValue = calculateAverageOrderValue(totalOrders, totalRevenue);

        AnalyticsDTO analyticsDTO = AnalyticsDTO.builder()
                .totalUsers(totalUsers)
                .totalOrders(totalOrders)
                .totalRevenue(totalRevenue)
                .averageOrderValue(averageOrderValue)
                .monthlySales(getMonthlySalesData())
                .mostPopularProducts(getMostPopularProducts())
                .lowStockProducts(getLowStockProducts())
                .build();

        return analyticsDTO;
    }

    @Override
    public List<StockPredictionDTO> getStockPredictions() {
        log.info("Generating stock predictions");

        List<Product> products = productRepository.findAll();
        return products.stream().map(product -> {
            // Mock prediction logic - In real scenario, this would call Python ML model
            int currentStock = product.getStockQuantity();
            int predictedStock = calculatePredictedStock(product);
            String recommendation = getStockRecommendation(currentStock, predictedStock);

            return StockPredictionDTO.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .currentStock(currentStock)
                    .predictedStock(predictedStock)
                    .predictionAccuracy(0.85)
                    .recommendation(recommendation)
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void exportSalesData() {
        log.info("Exporting sales data for Python ML model");
        // This would export data to a file or API that Python model can consume
        List<Object[]> topSellingProducts = orderItemRepository.findTopSellingProducts();
        log.info("Exported {} top selling products", topSellingProducts.size());
    }

    private List<MonthlySalesDTO> getMonthlySalesData() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sixMonthsAgo = now.minusMonths(6);

        List<Order> orders = orderRepository.findOrdersByDateRange(sixMonthsAgo, now);

        Map<YearMonth, MonthlySalesDTO> monthlySalesMap = new TreeMap<>(Comparator.naturalOrder());

        for (Order order : orders) {
            YearMonth month = YearMonth.from(order.getOrderDate());
            monthlySalesMap.putIfAbsent(month, MonthlySalesDTO.builder()
                    .month(month.toString())
                    .revenue(BigDecimal.ZERO)
                    .orderCount(0L)
                    .build());

            MonthlySalesDTO monthlySales = monthlySalesMap.get(month);
            monthlySales.setRevenue(monthlySales.getRevenue().add(order.getTotalAmount()));
            monthlySales.setOrderCount(monthlySales.getOrderCount() + 1);
        }

        return new ArrayList<>(monthlySalesMap.values());
    }

    private List<PopularProductDTO> getMostPopularProducts() {
        List<Object[]> results = orderItemRepository.findTopSellingProducts();
        return results.stream().limit(10).map(result -> {
            Long productId = ((Number) result[0]).longValue();
            Long totalSold = ((Number) result[1]).longValue();
            Product product = productRepository.findById(productId).orElse(null);

            if (product != null) {
                BigDecimal totalRevenue = product.getPrice().multiply(new BigDecimal(totalSold));
                return PopularProductDTO.builder()
                        .productId(productId)
                        .productName(product.getName())
                        .totalSold(totalSold)
                        .totalRevenue(totalRevenue)
                        .build();
            }
            return null;
        })
        .filter(Objects::nonNull)
        .collect(Collectors.toList());
    }

    private List<LowStockProductDTO> getLowStockProducts() {
        List<Product> lowStockProducts = productRepository.findByStockQuantityLessThan(50);
        return lowStockProducts.stream().limit(10).map(product -> 
            LowStockProductDTO.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .currentStock(product.getStockQuantity())
                    .threshold(50)
                    .build()
        ).collect(Collectors.toList());
    }

    private BigDecimal calculateAverageOrderValue(Long totalOrders, BigDecimal totalRevenue) {
        if (totalOrders == 0) {
            return BigDecimal.ZERO;
        }
        return totalRevenue.divide(new BigDecimal(totalOrders), 2, BigDecimal.ROUND_HALF_UP);
    }

    private int calculatePredictedStock(Product product) {
        // Mock prediction based on sales history
        List<Object[]> topProducts = orderItemRepository.findTopSellingProducts();
        Optional<Object[]> productSales = topProducts.stream()
                .filter(result -> ((Number) result[0]).longValue() == product.getId())
                .findFirst();

        if (productSales.isPresent()) {
            long monthlySalesRate = ((Number) productSales.get()[1]).longValue() / 6; // Average from 6 months
            return (int) (product.getStockQuantity() - monthlySalesRate);
        }
        return product.getStockQuantity();
    }

    private String getStockRecommendation(int currentStock, int predictedStock) {
        if (predictedStock < 0) {
            return "URGENT: Reorder immediately";
        } else if (currentStock < 20) {
            return "HIGH PRIORITY: Reorder soon";
        } else if (currentStock < 50) {
            return "MEDIUM: Plan reorder";
        } else {
            return "NORMAL: Stock sufficient";
        }
    }
}
