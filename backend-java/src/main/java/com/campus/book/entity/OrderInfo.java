package com.campus.book.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Data
@Entity
@Table(name = "order_info")
public class OrderInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Integer orderId;

    @Column(name = "status", nullable = false)
    private String status = "待确认";

    @CreationTimestamp
    @Column(name = "order_time", nullable = false, updatable = false)
    private LocalDateTime orderTime;

    @Column(name = "confirm_time")
    private LocalDateTime confirmTime;

    @Column(name = "complete_time")
    private LocalDateTime completeTime;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_id", nullable = false, unique = true)
    private Book book;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Map<String, Object> toMap() {
        return toMap(false);
    }

    public Map<String, Object> toMap(boolean includeDetail) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("order_id", orderId);
        m.put("status", status);
        m.put("order_time", orderTime != null ? orderTime.format(FMT) : null);
        m.put("confirm_time", confirmTime != null ? confirmTime.format(FMT) : null);
        m.put("complete_time", completeTime != null ? completeTime.format(FMT) : null);
        m.put("buyer_id", buyer != null ? buyer.getUserId() : null);
        m.put("book_id", book != null ? book.getBookId() : null);
        if (includeDetail) {
            if (book != null) {
                m.put("book_title", book.getTitle());
                m.put("book_sale_price", book.getSalePrice());
                m.put("seller_id", book.getSeller() != null ? book.getSeller().getUserId() : null);
                m.put("seller_name", book.getSeller() != null ? book.getSeller().getUserName() : null);
                m.put("seller_phone", book.getSeller() != null ? book.getSeller().getPhone() : null);
            }
            if (buyer != null) {
                m.put("buyer_name", buyer.getUserName());
                m.put("buyer_phone", buyer.getPhone());
            }
        }
        return m;
    }
}
