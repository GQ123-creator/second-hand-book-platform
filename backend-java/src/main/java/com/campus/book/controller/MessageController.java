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
@RequestMapping("/api/message")
public class MessageController {

    @Autowired private MessageRepository messageRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private UserRepository userRepository;

    @GetMapping("/book/{bookId}")
    public Result bookMessages(@PathVariable Integer bookId,
                               @RequestParam(defaultValue = "1") int page,
                               @RequestParam(defaultValue = "20") int per_page) {
        PageRequest pr = PageRequest.of(page - 1, per_page, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Message> p = messageRepository.findByBookId(bookId, pr);
        return Result.ok(Result.pageData(
                p.getContent().stream().map(Message::toMap).collect(Collectors.toList()),
                p.getTotalElements(), page, per_page));
    }

    @PostMapping("/add")
    public Result add(@RequestBody Map<String, Object> body) {
        User user = UserContext.getCurrentUser();
        if (!"active".equals(user.getStatus())) return Result.error(403, "账号未审核通过");

        Integer bookId = (Integer) body.get("book_id");
        String content = (body.get("content") == null) ? "" : body.get("content").toString().trim();
        if (bookId == null || content.isEmpty()) return Result.error("参数不完整");

        Book book = bookRepository.findById(bookId).orElse(null);
        if (book == null) return Result.error(404, "书籍不存在");

        Message msg = new Message();
        msg.setContent(content);
        msg.setUser(user);
        msg.setBook(book);
        messageRepository.save(msg);

        return Result.ok("留言成功", msg.toMap());
    }

    @PutMapping("/reply/{id}")
    public Result reply(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        User user = UserContext.getCurrentUser();
        Message msg = messageRepository.findById(id).orElse(null);
        if (msg == null) return Result.error(404, "留言不存在");
        if (!msg.getBook().getSeller().getUserId().equals(user.getUserId()))
            return Result.error(403, "只能回复自己书籍下的留言");

        String replyContent = (body.get("reply_content") == null) ? "" : body.get("reply_content").trim();
        if (replyContent.isEmpty()) return Result.error("回复内容不能为空");

        msg.setReplyContent(replyContent);
        msg.setReplyTime(LocalDateTime.now());
        messageRepository.save(msg);

        return Result.ok("回复成功", msg.toMap());
    }

    @GetMapping("/my")
    public Result myMessages(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "10") int per_page) {
        User user = UserContext.getCurrentUser();
        PageRequest pr = PageRequest.of(page - 1, per_page, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Message> p = messageRepository.findByUserId(user.getUserId(), pr);
        return Result.ok(Result.pageData(
                p.getContent().stream().map(Message::toMap).collect(Collectors.toList()),
                p.getTotalElements(), page, per_page));
    }

    @GetMapping("/seller/pending")
    public Result sellerPending() {
        User user = UserContext.getCurrentUser();
        List<Map<String, Object>> list = messageRepository.findPendingBySellerId(user.getUserId())
                .stream().map(Message::toMap).collect(Collectors.toList());
        return Result.ok(list);
    }

    // 卖家所有留言（分页），包含已回复和未回复
    @GetMapping("/seller/all")
    public Result sellerAll(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "10") int per_page) {
        User user = UserContext.getCurrentUser();
        PageRequest pr = PageRequest.of(page - 1, per_page, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<Message> p = messageRepository.findBySellerId(user.getUserId(), pr);
        return Result.ok(Result.pageData(
                p.getContent().stream().map(Message::toMap).collect(Collectors.toList()),
                p.getTotalElements(), page, per_page));
    }

    // 当前用户新消息数量（卖家未回复 + 买家收到回复），仅统计上次查看之后的新消息
    @GetMapping("/unread-count")
    public Result unreadCount() {
        User user = UserContext.getCurrentUser();
        LocalDateTime readTime = user.getMessageReadTime();
        if (readTime == null) readTime = LocalDateTime.of(2000, 1, 1, 0, 0);
        long sellerUnread = messageRepository.countUnreadForSeller(user.getUserId(), readTime);
        long buyerReplied = messageRepository.countRepliedForBuyer(user.getUserId(), readTime);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", sellerUnread + buyerReplied);
        data.put("seller_unread", sellerUnread);
        data.put("buyer_replied", buyerReplied);
        return Result.ok(data);
    }

    // 标记消息为已读：更新用户的最后查看时间
    @PutMapping("/mark-read")
    public Result markRead() {
        User user = UserContext.getCurrentUser();
        user.setMessageReadTime(LocalDateTime.now());
        userRepository.save(user);
        return Result.ok("已标记为已读");
    }

    // ==================== 管理员接口 ====================

    @GetMapping("/admin/list")
    public Result adminList(@RequestParam(defaultValue = "1") int page,
                            @RequestParam(defaultValue = "20") int per_page) {
        PageRequest pr = PageRequest.of(page - 1, per_page);
        Page<Message> p = messageRepository.findAllMessages(pr);
        return Result.ok(Result.pageData(
                p.getContent().stream().map(Message::toMap).collect(Collectors.toList()),
                p.getTotalElements(), page, per_page));
    }

    @DeleteMapping("/admin/delete/{id}")
    public Result adminDelete(@PathVariable Integer id) {
        Message msg = messageRepository.findById(id).orElse(null);
        if (msg == null) return Result.error(404, "留言不存在");
        messageRepository.delete(msg);
        return Result.ok("删除成功");
    }
}
