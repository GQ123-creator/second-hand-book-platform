package com.campus.book.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Data
@Entity
@Table(name = "book")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id")
    private Integer bookId;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "author", nullable = false, length = 50)
    private String author;

    @Column(name = "original_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal originalPrice;

    @Column(name = "sale_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal salePrice;

    @Column(name = "`condition`", nullable = false)
    private String bookCondition;

    @Column(name = "image_path", length = 255)
    private String imagePath;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "status", nullable = false)
    private String status = "pending";

    @CreationTimestamp
    @Column(name = "publish_time", nullable = false, updatable = false)
    private LocalDateTime publishTime;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @OneToOne(mappedBy = "book", fetch = FetchType.LAZY)
    private OrderInfo order;

    @OneToMany(mappedBy = "book")
    private List<Message> messages = new ArrayList<>();

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Map<String, Object> toMap() {
        return toMap(false);
    }

    public Map<String, Object> toMap(boolean includeSeller) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("book_id", bookId);
        m.put("title", title);
        m.put("author", author);
        m.put("original_price", originalPrice);
        m.put("sale_price", salePrice);
        m.put("condition", bookCondition);
        m.put("image_path", imagePath != null && !imagePath.startsWith("/") ? "/" + imagePath : imagePath);
        m.put("description", description);
        m.put("status", status);
        m.put("publish_time", publishTime != null ? publishTime.format(FMT) : null);
        m.put("seller_id", seller != null ? seller.getUserId() : null);
        m.put("category_id", category != null ? category.getCategoryId() : null);
        m.put("category_name", category != null ? category.getCategoryName() : null);
        if (includeSeller && seller != null) {
            m.put("seller_name", seller.getUserName());
            m.put("seller_phone", seller.getPhone());
        }
        return m;
    }
}
