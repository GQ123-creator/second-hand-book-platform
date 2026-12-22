package com.campus.book.controller;

import com.campus.book.common.Result;
import com.campus.book.common.UserContext;
import com.campus.book.entity.*;
import com.campus.book.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired private OrderRepository orderRepository;
    @Autowired private BookRepository bookRepository;

    @PostMapping("/create")
    public Result create(@RequestBody Map<String, Object> body) {
        User user = UserContext.getCurrentUser();
        if (!"active".equals(user.getStatus())) return Result.error(403, "账号未审核通过，无法下单");

        Integer bookId = (Integer) body.get("book_id");
        if (bookId == null) return Result.error("请指定书籍");

        Book book = bookRepository.findById(bookId).orElse(null);
        if (book == null) return Result.error(404, "书籍不存在");
        if (!"listed".equals(book.getStatus())) return Result.error("该书籍未上架，无法购买");
        if (book.getSeller().getUserId().equals(user.getUserId())) return Result.error("不能购买自己发布的书籍");

        if (orderRepository.findByBookBookId(bookId).isPresent()) return Result.error("该书籍已有订单");

        OrderInfo order = new OrderInfo();
        order.setStatus("待确认");
        order.setBuyer(user);
        order.setBook(book);
        orderRepository.save(order);

        return Result.ok("下单成功，等待卖家确认", order.toMap(true));
    }

    @GetMapping("/my-buy")
    public Result myBuy(@RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "10") int per_page,
                        @RequestParam(defaultValue = "") String status) {
        User user = UserContext.getCurrentUser();
        PageRequest pr = PageRequest.of(page - 1, per_page, Sort.by(Sort.Direction.DESC, "orderTime"));
        Page<OrderInfo> p = orderRepository.findByBuyerIdAndStatus(user.getUserId(), status.isEmpty() ? null : status, pr);
        return Result.ok(Result.pageData(
                p.getContent().stream().map(o -> o.toMap(true)).collect(Collectors.toList()),
                p.getTotalElements(), page, per_page));
    }

    @GetMapping("/my-sell")
    public Result mySell(@RequestParam(defaultValue = "1") int page,
                         @RequestParam(defaultValue = "10") int per_page,
                         @RequestParam(defaultValue = "") String status) {
        User user = UserContext.getCurrentUser();
        PageRequest pr = PageRequest.of(page - 1, per_page, Sort.by(Sort.Direction.DESC, "orderTime"));
        Page<OrderInfo> p = orderRepository.findBySellerIdAndStatus(user.getUserId(), status.isEmpty() ? null : status, pr);
        return Result.ok(Result.pageData(
                p.getContent().stream().map(o -> o.toMap(true)).collect(Collectors.toList()),
                p.getTotalElements(), page, per_page));
    }

    // 当前用户所有订单（作为买家或卖家）
    @GetMapping("/my-all")
    public Result myAll(@RequestParam(defaultValue = "1") int page,
                        @RequestParam(defaultValue = "10") int per_page,
                        @RequestParam(defaultValue = "") String status) {
        User user = UserContext.getCurrentUser();
        PageRequest pr = PageRequest.of(page - 1, per_page, Sort.by(Sort.Direction.DESC, "orderTime"));
        Page<OrderInfo> p = orderRepository.findByUserIdAsBuyerOrSeller(user.getUserId(), status.isEmpty() ? null : status, pr);
        List<Map<String, Object>> list = p.getContent().stream().map(o -> {
            Map<String, Object> m = o.toMap(true);
            // 标记当前用户在订单中的角色
            if (user.getUserId().equals(o.getBook().getSeller().getUserId())) {
                m.put("my_role", "卖家");
            } else {
                m.put("my_role", "买家");
            }
            return m;
        }).collect(Collectors.toList());
        return Result.ok(Result.pageData(list, p.getTotalElements(), page, per_page));
    }

    @PutMapping("/confirm/{id}")
    public Result confirm(@PathVariable Integer id) {
        User user = UserContext.getCurrentUser();
        OrderInfo order = orderRepository.findById(id).orElse(null);
        if (order == null) return Result.error(404, "订单不存在");
        if (!order.getBook().getSeller().getUserId().equals(user.getUserId()))
            return Result.error(403, "只能确认自己书籍的订单");
        if (!"待确认".equals(order.getStatus())) return Result.error("当前订单状态不允许确认");

        order.setStatus("交易中");
        order.setConfirmTime(LocalDateTime.now());
        orderRepository.save(order);
        return Result.ok("已确认订单");
    }

    @PutMapping("/complete/{id}")
    public Result complete(@PathVariable Integer id) {
        User user = UserContext.getCurrentUser();
        OrderInfo order = orderRepository.findById(id).orElse(null);
        if (order == null) return Result.error(404, "订单不存在");
        if (!order.getBuyer().getUserId().equals(user.getUserId()))
            return Result.error(403, "只能完成自己的订单");
        if (!"交易中".equals(order.getStatus())) return Result.error("当前订单状态不允许确认收货");

        order.setStatus("已完成");
        order.setCompleteTime(LocalDateTime.now());
        orderRepository.save(order);
        return Result.ok("已确认收货，交易完成");
    }

    @PutMapping("/cancel/{id}")
    public Result cancel(@PathVariable Integer id) {
        User user = UserContext.getCurrentUser();
        OrderInfo order = orderRepository.findById(id).orElse(null);
        if (order == null) return Result.error(404, "订单不存在");
        if (!order.getBuyer().getUserId().equals(user.getUserId()))
            return Result.error(403, "只能取消自己的订单");
        if (!"待确认".equals(order.getStatus())) return Result.error("当前订单状态不允许取消");

        order.setStatus("已取消");
        orderRepository.save(order);
        return Result.ok("订单已取消");
    }

    @GetMapping("/admin/list")
    public Result adminList(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int per_page,
                            @RequestParam(defaultValue = "") String status) {
        PageRequest pr = PageRequest.of(page - 1, per_page, Sort.by(Sort.Direction.DESC, "orderTime"));
        Page<OrderInfo> p = orderRepository.adminFindAll(status.isEmpty() ? null : status, pr);
        return Result.ok(Result.pageData(
                p.getContent().stream().map(o -> o.toMap(true)).collect(Collectors.toList()),
                p.getTotalElements(), page, per_page));
    }

    // 当前用户订单待处理数量（合并）
    @GetMapping("/unread-count")
    public Result orderUnreadCount() {
        User user = UserContext.getCurrentUser();
        long sellerPending = orderRepository.countPendingForSeller(user.getUserId());
        long buyerActive = orderRepository.countActiveForBuyer(user.getUserId());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("seller_pending", sellerPending);
        data.put("buyer_active", buyerActive);
        data.put("total", sellerPending + buyerActive);
        return Result.ok(data);
    }
}
