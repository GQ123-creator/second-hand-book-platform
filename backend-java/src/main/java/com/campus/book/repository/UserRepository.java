package com.campus.book.repository;

import com.campus.book.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUserNo(String userNo);

    boolean existsByUserNo(String userNo);

    @Query("SELECT u FROM User u WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR u.userNo LIKE %:keyword% OR u.userName LIKE %:keyword% OR u.phone LIKE %:keyword%) " +
           "AND (:role IS NULL OR :role = '' OR u.role = :role) " +
           "AND (:status IS NULL OR :status = '' OR u.status = :status)")
    Page<User> search(@Param("keyword") String keyword,
                      @Param("role") String role,
                      @Param("status") String status,
                      Pageable pageable);
}
