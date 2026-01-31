package com.bookyourorder.bookyourorder.settlement.repository;

import com.bookyourorder.bookyourorder.settlement.entity.Settlement;
import com.bookyourorder.bookyourorder.settlement.entity.SettlementStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    
    // Find settlements for a restaurant
    List<Settlement> findByRestaurantId(Long restaurantId);
    
    // Find settlements for a restaurant by status
    List<Settlement> findByRestaurantIdAndStatus(Long restaurantId, SettlementStatus status);
    
    // Find latest settlement for restaurant
    Optional<Settlement> findFirstByRestaurantIdOrderBySettlementPeriodEndDesc(Long restaurantId);
    
    // Find settlements in date range
    @Query("SELECT s FROM Settlement s WHERE s.restaurantId = :restaurantId " +
           "AND s.settlementPeriodStart >= :startDate " +
           "AND s.settlementPeriodEnd <= :endDate " +
           "ORDER BY s.settlementPeriodStart DESC")
    List<Settlement> findByRestaurantIdAndDateRange(
        @Param("restaurantId") Long restaurantId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    // Find all pending settlements (awaiting restaurant action)
    List<Settlement> findByStatus(SettlementStatus status);
    
    // Find settled settlements by date
    List<Settlement> findByStatusAndSettledAtBetween(
        SettlementStatus status,
        java.time.LocalDateTime start,
        java.time.LocalDateTime end
    );
}
