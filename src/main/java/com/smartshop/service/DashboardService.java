package com.smartshop.service;

import com.smartshop.dto.AnalyticsDTO;
import com.smartshop.dto.StockPredictionDTO;

import java.util.List;

public interface DashboardService {
    AnalyticsDTO getDashboardStats();
    List<StockPredictionDTO> getStockPredictions();
    void exportSalesData();
}
