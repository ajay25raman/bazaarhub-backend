package com.bazaarhub.backend.order.infrastructure.persistence.repository;

import com.bazaarhub.backend.order.infrastructure.persistence.entity.OrderStatusHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface SpringDataOrderStatusHistoryRepository extends JpaRepository<OrderStatusHistoryEntity, Long> {

    List<OrderStatusHistoryEntity> findByOrderIdOrderByCreatedAtDesc(Long orderId);

    List<OrderStatusHistoryEntity> findBySellerOrderIdOrderByCreatedAtDesc(Long sellerOrderId);

    @Query("SELECT h FROM OrderStatusHistoryEntity h LEFT JOIN FETCH h.changedBy WHERE h.order.id = :orderId ORDER BY h.createdAt DESC")
    List<OrderStatusHistoryEntity> findByOrderIdWithChangedByOrderByCreatedAtDesc(@Param("orderId") Long orderId);

    @Query("SELECT h FROM OrderStatusHistoryEntity h LEFT JOIN FETCH h.changedBy WHERE h.sellerOrder.id IN :sellerOrderIds ORDER BY h.createdAt DESC")
    List<OrderStatusHistoryEntity> findBySellerOrderIdInWithChangedByOrderByCreatedAtDesc(@Param("sellerOrderIds") Collection<Long> sellerOrderIds);

    @Query("SELECT h FROM OrderStatusHistoryEntity h LEFT JOIN FETCH h.changedBy WHERE h.sellerOrder.id = :sellerOrderId ORDER BY h.createdAt DESC")
    List<OrderStatusHistoryEntity> findBySellerOrderIdWithChangedByOrderByCreatedAtDesc(@Param("sellerOrderId") Long sellerOrderId);

    List<OrderStatusHistoryEntity> findByOrderIdOrSellerOrderIdOrderByCreatedAtDesc(Long orderId, Long sellerOrderId);
}
