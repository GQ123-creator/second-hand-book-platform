package com.campus.book.controller;

import com.campus.book.common.Result;
import com.campus.book.common.UserContext;
import com.campus.book.entity.*;
import com.campus.book.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static com.campus.book.common.TextUtil.trim;

@RestController
@RequestMapping("/api/book")
public class BookController {

    private static final List<String> VALID_CONDITIONS =
            List.of("全新", "九成新", "八成新", "七成新", "六成新及以下");

    @Autowired private BookRepository bookRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private MessageRepository messageRepository;

    // 判断书籍是否已售出（存在非取消的订单）
    private boolean isSold(Book b) {
        return orderRepository.findByBookBookId(b.getBookId())
                .map(o -> !"已取消".equals(o.getStatus()))
                .orElse(false);
    }

    private Map<String, Object> toMapWithSold(Book b, boolean includeDetail) {
        return toMapWithSold(b, includeDetail, isSold(b));
    }

    private Map<String, Object> toMapWithSold(Book b, boolean includeDetail, boolean sold) {
        Map<String, Object> m = b.toMap(includeDetail);
        m.put("sold", sold);
        return m;
    }

    // ==================== 前台接口 ====================

    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "12") int per_page,
                       @RequestParam(defaultValue = "") String keyword,
                       @RequestParam(required = false) Integer category_id,
                       @RequestParam(required = false) BigDecimal min_price,
                       @RequestParam(required = false) BigDecimal max_price,
                       @RequestParam(defaultValue = "newest") String sort) {
        Sort s;
        switch (sort) {
            case "price_asc": s = Sort.by("salePrice"); break;
            case "price_desc": s = Sort.by(Sort.Direction.DESC, "salePrice"); break;
            default: s = Sort.by(Sort.Direction.DESC, "publishTime");
        }
        PageRequest pr = PageRequest.of(page - 1, per_page, s);
        Page<Book> p = bookRepository.searchListed(keyword.isEmpty() ? null : keyword, category_id, min_price, max_price, pr);

        // 一次查询取出本页所有已售 bookId，避免逐本书查订单的 N+1 问题
        List<Integer> bookIds = p.getContent().stream().map(Book::getBookId).collect(Collectors.toList());
        Set<Integer> soldIds = bookIds.isEmpty() ? Collections.emptySet() : orderRepository.findSoldBookIds(bookIds);

        return Result.ok(Result.pageData(
                p.getContent().stream()
                        .map(b -> toMapWithSold(b, true, soldIds.contains(b.getBookId())))
                        .collect(Collectors.toList()),
                p.getTotalElements(), page, per_page));
    }

    @GetMapping("/detail/{id}")
    public Result detail(@PathVariable Integer id) {
        Book b = bookRepository.findById(id).orElse(null);
        if (b == null) return Result.error(404, "书籍不存在");
        return Result.ok(toMapWithSold(b, true));
    }

    // ==================== 卖家接口 ====================

    @PostMapping("/publish")
    public Result publish(@RequestBody Map<String, Object> body) {
        User user = UserContext.getCurrentUser();
        if (!"active".equals(user.getStatus())) return Result.error(403, "账号未审核通过，无法发布");

        String title = trim((String) body.get("title"));
        String author = trim((String) body.get("author"));
        String condition = trim((String) body.get("condition"));
        String desc = trim((String) body.get("description"));
        String imagePath = trim((String) body.getOrDefault("image_path", ""));

        if (title.isEmpty() || author.isEmpty() || condition.isEmpty() || body.get("category_id") == null) {
            return Result.error("请填写完整的书籍信息");
        }

        BigDecimal originalPrice, salePrice;
        try {
            originalPrice = new BigDecimal(body.get("original_price").toString());
            salePrice = new BigDecimal(body.get("sale_price").toString());
        } catch (Exception e) {
            return Result.error("价格格式不正确");
        }
        if (originalPrice.compareTo(BigDecimal.ZERO) <= 0 || salePrice.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("价格必须大于0");
        }

        if (!VALID_CONDITIONS.contains(condition)) return Result.error("成色选项不正确");

        Integer categoryId = (Integer) body.get("category_id");
        Category category = categoryRepository.findById(categoryId).orElse(null);
        if (category == null) return Result.error("分类不存在");

        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setOriginalPrice(originalPrice);
        book.setSalePrice(salePrice);
        book.setBookCondition(condition);
        book.setImagePath(imagePath);
        book.setDescription(desc);
        book.setStatus("pending");
        book.setSeller(user);
        book.setCategory(category);
        bookRepository.save(book);

        return Result.ok("发布成功，等待管理员审核", book.toMap());
    }

    @GetMapping("/my")
    public Result myBooks(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int per_page,
                          @RequestParam(defaultValue = "") String status) {
        User user = UserContext.getCurrentUser();
        PageRequest pr = PageRequest.of(page - 1, per_page, Sort.by(Sort.Direction.DESC, "publishTime"));
        Page<Book> p = bookRepository.findBySellerIdAndStatus(user.getUserId(), status.isEmpty() ? null : status, pr);
        return Result.ok(Result.pageData(
                p.getContent().stream().map(Book::toMap).collect(Collectors.toList()),
                p.getTotalElements(), page, per_page));
    }

    @PutMapping("/update/{id}")
    public Result update(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        User user = UserContext.getCurrentUser();
        Book book = bookRepository.findById(id).orElse(null);
        if (book == null) return Result.error(404, "书籍不存在");
        if (!book.getSeller().getUserId().equals(user.getUserId())) return Result.error(403, "只能修改自己发布的书籍");

        if (body.containsKey("title")) {
            String v = trim((String) body.get("title"));
            if (!v.isEmpty()) book.setTitle(v);
        }
        if (body.containsKey("author")) {
            String v = trim((String) body.get("author"));
            if (!v.isEmpty()) book.setAuthor(v);
        }
        if (body.containsKey("original_price")) {
            try {
                BigDecimal v = new BigDecimal(body.get("original_price").toString());
                if (v.compareTo(BigDecimal.ZERO) > 0) book.setOriginalPrice(v);
            } catch (Exception ignored) { }
        }
        if (body.containsKey("sale_price")) {
            try {
                BigDecimal v = new BigDecimal(body.get("sale_price").toString());
                if (v.compareTo(BigDecimal.ZERO) > 0) book.setSalePrice(v);
            } catch (Exception ignored) { }
        }
        if (body.containsKey("condition") && VALID_CONDITIONS.contains(body.get("condition"))) {
            book.setBookCondition((String) body.get("condition"));
        }
        if (body.containsKey("category_id")) {
            Category c = categoryRepository.findById((Integer) body.get("category_id")).orElse(null);
            if (c != null) book.setCategory(c);
        }
        if (body.containsKey("image_path")) book.setImagePath((String) body.get("image_path"));
        if (body.containsKey("description")) book.setDescription((String) body.get("description"));
        if ("delisted".equals(book.getStatus())) book.setStatus("pending");

        bookRepository.save(book);
        return Result.ok("修改成功", book.toMap());
    }

    @PutMapping("/toggle/{id}")
    public Result toggle(@PathVariable Integer id) {
        User user = UserContext.getCurrentUser();
        Book book = bookRepository.findById(id).orElse(null);
        if (book == null) return Result.error(404, "书籍不存在");
        if (!book.getSeller().getUserId().equals(user.getUserId())) return Result.error(403, "只能操作自己发布的书籍");

        if ("listed".equals(book.getStatus())) {
            book.setStatus("delisted");
            bookRepository.save(book);
            return Result.ok("已下架");
        } else if ("delisted".equals(book.getStatus())) {
            book.setStatus("pending");
            bookRepository.save(book);
            return Result.ok("已提交上架申请，等待审核");
        }
        return Result.error("当前状态不允许此操作");
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        User user = UserContext.getCurrentUser();
        Book book = bookRepository.findById(id).orElse(null);
        if (book == null) return Result.error(404, "书籍不存在");
        if (!book.getSeller().getUserId().equals(user.getUserId())) return Result.error(403, "只能删除自己发布的书籍");

        // 检查未完成订单
        OrderInfo activeOrder = orderRepository.findByBookBookId(id).orElse(null);
        if (activeOrder != null && List.of("待确认", "交易中").contains(activeOrder.getStatus())) {
            return Result.error("该书有进行中的订单，无法删除");
        }
        messageRepository.deleteByBookBookId(id);
        bookRepository.delete(book);
        return Result.ok("删除成功");
    }

    // ==================== 管理员接口 ====================

    @GetMapping("/admin/list")
    public Result adminList(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int per_page,
                            @RequestParam(defaultValue = "") String status,
                            @RequestParam(defaultValue = "") String keyword) {
        PageRequest pr = PageRequest.of(page - 1, per_page, Sort.by(Sort.Direction.DESC, "publishTime"));
        Page<Book> p = bookRepository.adminSearch(status.isEmpty() ? null : status, keyword.isEmpty() ? null : keyword, pr);
        return Result.ok(Result.pageData(
                p.getContent().stream().map(b -> b.toMap(true)).collect(Collectors.toList()),
                p.getTotalElements(), page, per_page));
    }

    @PutMapping("/admin/audit/{id}")
    public Result audit(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        Book book = bookRepository.findById(id).orElse(null);
        if (book == null) return Result.error(404, "书籍不存在");
        String action = body.get("action");
        if ("approve".equals(action)) {
            book.setStatus("listed");
            bookRepository.save(book);
            return Result.ok("审核通过，已上架");
        } else if ("reject".equals(action)) {
            book.setStatus("delisted");
            bookRepository.save(book);
            return Result.ok("已拒绝并下架");
        }
        return Result.error("无效操作");
    }

    // 管理员更新书籍封面图片
    @PutMapping("/admin/update-image/{id}")
    public Result adminUpdateImage(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        Book book = bookRepository.findById(id).orElse(null);
        if (book == null) return Result.error(404, "书籍不存在");
        String imagePath = body.get("image_path");
        if (imagePath == null || imagePath.isEmpty()) return Result.error("图片路径不能为空");
        book.setImagePath(imagePath);
        bookRepository.save(book);
        return Result.ok("图片更新成功", book.toMap());
    }

    @DeleteMapping("/admin/delete/{id}")
    public Result adminDelete(@PathVariable Integer id) {
        Book book = bookRepository.findById(id).orElse(null);
        if (book == null) return Result.error(404, "书籍不存在");
        messageRepository.deleteByBookBookId(id);
        bookRepository.delete(book);
        return Result.ok("删除成功");
    }

    @GetMapping("/admin/stats")
    public Result stats() {
        Map<String, Object> data = new LinkedHashMap<>();

        // 各分类书籍数量
        List<Map<String, Object>> categoryStats = categoryRepository.findAll().stream().map(c -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", c.getCategoryName());
            m.put("count", bookRepository.countByCategoryId(c.getCategoryId()));
            return m;
        }).collect(Collectors.toList());
        data.put("category_stats", categoryStats);

        // 月度成交量 (简化: 返回总览)
        data.put("monthly_orders", List.of());

        // 总览
        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("total_books", bookRepository.count());
        overview.put("listed_books", bookRepository.countByStatus("listed"));
        overview.put("pending_books", bookRepository.countByStatus("pending"));
        overview.put("total_orders", orderRepository.count());
        overview.put("completed_orders", orderRepository.countByStatusIn(List.of("已完成")));
        data.put("overview", overview);

        return Result.ok(data);
    }
}
