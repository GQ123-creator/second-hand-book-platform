package com.campus.book.repository;

import com.campus.book.entity.OrderInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface OrderRepository extends JpaRepository<OrderInfo, Integer> {

    @Query("SELECT o FROM OrderInfo o WHERE o.book.bookId = :bookId")
    Optional<OrderInfo> findByBookBookId(@Param("bookId") Integer bookId);

    // 批量查询已售出的 bookId（存在非“已取消”的订单），避免列表逐条查询的 N+1 问题
    @Query("SELECT o.book.bookId FROM OrderInfo o WHERE o.book.bookId IN :bookIds AND o.status <> '已取消'")
    Set<Integer> findSoldBookIds(@Param("bookIds") Collection<Integer> bookIds);

    @Query("SELECT o FROM OrderInfo o WHERE o.buyer.userId = :buyerId AND (:status IS NULL OR :status = '' OR o.status = :status) ORDER BY o.orderTime DESC")
    Page<OrderInfo> findByBuyerIdAndStatus(@Param("buyerId") Integer buyerId,
                                           @Param("status") String status,
                                           Pageable pageable);

    @Query("SELECT o FROM OrderInfo o WHERE o.book.seller.userId = :sellerId AND (:status IS NULL OR :status = '' OR o.status = :status) ORDER BY o.orderTime DESC")
    Page<OrderInfo> findBySellerIdAndStatus(@Param("sellerId") Integer sellerId,
                                            @Param("status") String status,
                                            Pageable pageable);

    @Query("SELECT o FROM OrderInfo o WHERE (:status IS NULL OR :status = '' OR o.status = :status) ORDER BY o.orderTime DESC")
    Page<OrderInfo> adminFindAll(@Param("status") String status, Pageable pageable);

    long countByStatusIn(List<String> statuses);

    // 卖家待处理订单数（待确认）
    @Query("SELECT COUNT(o) FROM OrderInfo o WHERE o.book.seller.userId = :sellerId AND o.status = '待确认'")
    long countPendingForSeller(@Param("sellerId") Integer sellerId);

    // 买家待处理订单数（交易中，等待买家确认收货）
    @Query("SELECT COUNT(o) FROM OrderInfo o WHERE o.buyer.userId = :buyerId AND o.status = '交易中'")
    long countActiveForBuyer(@Param("buyerId") Integer buyerId);

    // 查询用户相关的所有订单（作为买家或卖家）
    @Query("SELECT o FROM OrderInfo o WHERE (o.buyer.userId = :userId OR o.book.seller.userId = :userId) " +
           "AND (:status IS NULL OR :status = '' OR o.status = :status) ORDER BY o.orderTime DESC")
    Page<OrderInfo> findByUserIdAsBuyerOrSeller(@Param("userId") Integer userId,
                                                 @Param("status") String status,
                                                 Pageable pageable);

    // 用户所有需要处理的订单数（卖家待确认 + 买家交易中）
    @Query("SELECT COUNT(o) FROM OrderInfo o WHERE o.book.seller.userId = :userId AND o.status = '待确认' " +
           "UNION ALL " +
           "SELECT COUNT(o) FROM OrderInfo o WHERE o.buyer.userId = :userId AND o.status = '交易中'")
    long countNeedsAttention(@Param("userId") Integer userId);
}
