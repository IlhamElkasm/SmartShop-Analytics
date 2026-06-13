package com.smartshop.repository;

import com.smartshop.entity.SalesHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SalesHistoryRepository extends JpaRepository<SalesHistory, Long> {
    
    List<SalesHistory> findByProductId(Long productId);
    
    @Query("SELECT sh FROM SalesHistory sh WHERE sh.saleDate BETWEEN :startDate AND :endDate ORDER BY sh.saleDate DESC")
    List<SalesHistory> findSalesByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}