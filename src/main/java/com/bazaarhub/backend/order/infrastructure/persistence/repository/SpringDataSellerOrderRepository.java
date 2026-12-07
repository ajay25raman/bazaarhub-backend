package com.bazaarhub.backend.order.infrastructure.persistence.repository;

import com.bazaarhub.backend.order.domain.model.SellerOrderStatus;
import com.bazaarhub.backend.order.infrastructure.persistence.entity.SellerOrderEntity;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SpringDataSellerOrderRepository extends JpaRepository<SellerOrderEntity, Long>, JpaSpecificationExecutor<SellerOrderEntity> {

    @Override
    @EntityGraph(attributePaths = {"order", "order.shippingAddress", "seller", "seller.store"})
    @NonNull Page<SellerOrderEntity> findAll(@NonNull Specification<SellerOrderEntity> spec, @NonNull Pageable pageable);

    Optional<SellerOrderEntity> findBySubOrderNumber(String subOrderNumber);

    Optional<SellerOrderEntity> findByIdAndSellerId(Long id, Long sellerId);

    Optional<SellerOrderEntity> findBySubOrderNumberAndSellerId(String subOrderNumber, Long sellerId);

    List<SellerOrderEntity> findByOrderId(Long orderId);

    @Query("SELECT so FROM SellerOrderEntity so JOIN FETCH so.seller s LEFT JOIN FETCH s.store WHERE so.order.id = :orderId")
    List<SellerOrderEntity> findByOrderIdWithSeller(@Param("orderId") Long orderId);

    @Query("SELECT so.order.id, COUNT(so.id) FROM SellerOrderEntity so WHERE so.order.id IN :orderIds GROUP BY so.order.id")
    List<Object[]> countByOrderIdInGroupByOrderId(@Param("orderIds") Collection<Long> orderIds);

    Optional<SellerOrderEntity> findByOrderIdAndSellerId(Long orderId, Long sellerId);

    @EntityGraph(attributePaths = {"order", "order.shippingAddress", "seller", "seller.store"})
    Page<SellerOrderEntity> findBySellerId(Long sellerId, Pageable pageable);

    @EntityGraph(attributePaths = {"order", "order.shippingAddress", "seller", "seller.store"})
    Page<SellerOrderEntity> findBySellerIdAndStatus(Long sellerId, SellerOrderStatus status, Pageable pageable);

    boolean existsBySubOrderNumber(String subOrderNumber);

    @Query("SELECT COUNT(so) FROM SellerOrderEntity so WHERE so.seller.id = :sellerId AND so.createdAt BETWEEN :start AND :end")
    long countSellerOrdersBetween(@Param("sellerId") Long sellerId, @Param("start") Instant start, @Param("end") Instant end);

    @Query("SELECT COUNT(so) FROM SellerOrderEntity so WHERE so.seller.id = :sellerId AND so.status = :status AND so.createdAt BETWEEN :start AND :end")
    long countSellerOrdersByStatusBetween(@Param("sellerId") Long sellerId, @Param("status") SellerOrderStatus status, @Param("start") Instant start, @Param("end") Instant end);

    @Query("SELECT COALESCE(SUM(so.subtotal), 0) FROM SellerOrderEntity so WHERE so.seller.id = :sellerId AND so.createdAt BETWEEN :start AND :end")
    BigDecimal sumSubtotalBySellerIdBetween(@Param("sellerId") Long sellerId, @Param("start") Instant start, @Param("end") Instant end);

    @Query("SELECT COALESCE(SUM(so.commissionAmount), 0) FROM SellerOrderEntity so WHERE so.seller.id = :sellerId AND so.createdAt BETWEEN :start AND :end")
    BigDecimal sumCommissionBySellerIdBetween(@Param("sellerId") Long sellerId, @Param("start") Instant start, @Param("end") Instant end);

    @Query("SELECT COALESCE(SUM(so.totalAmount), 0) FROM SellerOrderEntity so WHERE so.seller.id = :sellerId AND so.createdAt BETWEEN :start AND :end")
    BigDecimal sumTotalAmountBySellerIdBetween(@Param("sellerId") Long sellerId, @Param("start") Instant start, @Param("end") Instant end);

    @Query("SELECT so.status, COUNT(so) FROM SellerOrderEntity so WHERE so.seller.id = :sellerId AND so.createdAt BETWEEN :start AND :end GROUP BY so.status")
    List<Object[]> aggregateSellerOrderStatusCounts(@Param("sellerId") Long sellerId, @Param("start") Instant start, @Param("end") Instant end);

    @Query(value = "SELECT CAST(created_at AS DATE) as order_date, COUNT(id) as total_orders, COALESCE(SUM(subtotal), 0) as total_revenue FROM seller_orders WHERE seller_id = :sellerId AND created_at BETWEEN :start AND :end GROUP BY CAST(created_at AS DATE) ORDER BY order_date ASC", nativeQuery = true)
    List<Object[]> aggregateSellerDailySalesTrends(@Param("sellerId") Long sellerId, @Param("start") Instant start, @Param("end") Instant end);

    @Query("SELECT so.seller.id, so.seller.businessName, COUNT(so), COALESCE(SUM(so.subtotal), 0) FROM SellerOrderEntity so WHERE so.createdAt BETWEEN :start AND :end GROUP BY so.seller.id, so.seller.businessName ORDER BY SUM(so.subtotal) DESC")
    List<Object[]> findTopSellersByGMV(@Param("start") Instant start, @Param("end") Instant end, Pageable pageable);
}
