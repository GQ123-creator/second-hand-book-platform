package com.campus.book.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Data
@Entity
@Table(name = "user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "user_no", nullable = false, unique = true, length = 30)
    private String userNo;

    @Column(name = "user_name", nullable = false, length = 50)
    private String userName;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "phone", nullable = false, length = 11)
    private String phone;

    @Column(name = "role", nullable = false)
    private String role = "user";

    @Column(name = "status", nullable = false)
    private String status = "pending";

    @Column(name = "message_read_time")
    private LocalDateTime messageReadTime;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @OneToMany(mappedBy = "seller")
    private List<Book> books = new ArrayList<>();

    @OneToMany(mappedBy = "buyer")
    private List<OrderInfo> orders = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    private List<Message> messages = new ArrayList<>();

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("user_id", userId);
        m.put("user_no", userNo);
        m.put("user_name", userName);
        m.put("phone", phone);
        m.put("role", role);
        m.put("status", status);
        m.put("create_time", createTime != null ? createTime.format(FMT) : null);
        return m;
    }
}
