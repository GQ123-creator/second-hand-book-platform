package com.campus.book.repository;

import com.campus.book.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface BookRepository extends JpaRepository<Book, Integer> {

    @Query("SELECT b FROM Book b WHERE b.status = 'listed' " +
           "AND (:keyword IS NULL OR :keyword = '' OR b.title LIKE %:keyword% OR b.author LIKE %:keyword%) " +
           "AND (:categoryId IS NULL OR b.category.categoryId = :categoryId) " +
           "AND (:minPrice IS NULL OR b.salePrice >= :minPrice) " +
           "AND (:maxPrice IS NULL OR b.salePrice <= :maxPrice)")
    Page<Book> searchListed(@Param("keyword") String keyword,
                            @Param("categoryId") Integer categoryId,
                            @Param("minPrice") BigDecimal minPrice,
                            @Param("maxPrice") BigDecimal maxPrice,
                            Pageable pageable);

    @Query("SELECT b FROM Book b WHERE b.seller.userId = :sellerId ORDER BY b.publishTime DESC")
    Page<Book> findBySellerUserId(@Param("sellerId") Integer sellerId, Pageable pageable);

    @Query("SELECT b FROM Book b WHERE b.seller.userId = :sellerId AND (:status IS NULL OR :status = '' OR b.status = :status) ORDER BY b.publishTime DESC")
    Page<Book> findBySellerIdAndStatus(@Param("sellerId") Integer sellerId,
                                       @Param("status") String status,
                                       Pageable pageable);

    @Query("SELECT b FROM Book b WHERE " +
           "(:status IS NULL OR :status = '' OR b.status = :status) " +
           "AND (:keyword IS NULL OR :keyword = '' OR b.title LIKE %:keyword% OR b.author LIKE %:keyword%)")
    Page<Book> adminSearch(@Param("status") String status,
                           @Param("keyword") String keyword,
                           Pageable pageable);

    long countByStatus(String status);

    @Query("SELECT COUNT(b) FROM Book b WHERE b.category.categoryId = :categoryId")
    long countByCategoryId(@Param("categoryId") Integer categoryId);
}
