package com.campus.book.repository;

import com.campus.book.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Integer> {

    @Query("SELECT m FROM Message m WHERE m.book.bookId = :bookId ORDER BY m.createTime DESC")
    Page<Message> findByBookId(@Param("bookId") Integer bookId, Pageable pageable);

    @Query("SELECT m FROM Message m WHERE m.user.userId = :userId ORDER BY m.createTime DESC")
    Page<Message> findByUserId(@Param("userId") Integer userId, Pageable pageable);

    @Query("SELECT m FROM Message m WHERE m.book.seller.userId = :sellerId AND m.replyContent IS NULL ORDER BY m.createTime DESC")
    List<Message> findPendingBySellerId(@Param("sellerId") Integer sellerId);

    @Query("SELECT m FROM Message m WHERE m.book.seller.userId = :sellerId ORDER BY m.createTime DESC")
    Page<Message> findBySellerId(@Param("sellerId") Integer sellerId, Pageable pageable);

    @Query("SELECT m FROM Message m ORDER BY m.createTime DESC")
    Page<Message> findAllMessages(Pageable pageable);

    // 卖家未读：上次查看后收到的未回复留言
    @Query("SELECT COUNT(m) FROM Message m WHERE m.book.seller.userId = :sellerId " +
           "AND m.replyContent IS NULL AND m.createTime > :readTime")
    long countUnreadForSeller(@Param("sellerId") Integer sellerId, @Param("readTime") LocalDateTime readTime);

    // 买家未读：上次查看后卖家新回复的留言
    @Query("SELECT COUNT(m) FROM Message m WHERE m.user.userId = :userId " +
           "AND m.replyContent IS NOT NULL AND m.replyTime > :readTime")
    long countRepliedForBuyer(@Param("userId") Integer userId, @Param("readTime") LocalDateTime readTime);

    @Modifying
    @Transactional
    @Query("DELETE FROM Message m WHERE m.book.bookId = :bookId")
    void deleteByBookBookId(@Param("bookId") Integer bookId);
}
