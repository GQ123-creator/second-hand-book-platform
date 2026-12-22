package com.campus.book.controller;

import com.campus.book.common.Result;
import com.campus.book.entity.Category;
import com.campus.book.repository.BookRepository;
import com.campus.book.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.campus.book.common.TextUtil.trim;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BookRepository bookRepository;

    @GetMapping("/list")
    public Result list() {
        List<Map<String, Object>> list = categoryRepository.findAll(Sort.by("categoryId")).stream()
                .map(Category::toMap).collect(Collectors.toList());
        return Result.ok(list);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Map<String, String> body) {
        String name = trim(body.get("category_name"));
        String desc = trim(body.get("description"));
        if (name.isEmpty()) return Result.error("分类名称不能为空");
        if (categoryRepository.existsByCategoryName(name)) return Result.error("该分类名称已存在");
        Category c = new Category();
        c.setCategoryName(name);
        c.setDescription(desc);
        categoryRepository.save(c);
        return Result.ok("分类添加成功", c.toMap());
    }

    @PutMapping("/update/{id}")
    public Result update(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        Category c = categoryRepository.findById(id).orElse(null);
        if (c == null) return Result.error(404, "分类不存在");
        String name = trim(body.get("category_name"));
        if (name.isEmpty()) return Result.error("分类名称不能为空");
        // 名称被其他分类占用时才拒绝；改成返回统一错误，不再抛异常
        Optional<Category> exists = categoryRepository.findByCategoryName(name);
        if (exists.isPresent() && !exists.get().getCategoryId().equals(id)) {
            return Result.error("该分类名称已存在");
        }
        c.setCategoryName(name);
        c.setDescription(trim(body.get("description")));
        categoryRepository.save(c);
        return Result.ok("修改成功", c.toMap());
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        Category c = categoryRepository.findById(id).orElse(null);
        if (c == null) return Result.error(404, "分类不存在");
        long count = bookRepository.countByCategoryId(id);
        if (count > 0) return Result.error("该分类下有 " + count + " 本书籍，无法删除");
        categoryRepository.delete(c);
        return Result.ok("删除成功");
    }
}
