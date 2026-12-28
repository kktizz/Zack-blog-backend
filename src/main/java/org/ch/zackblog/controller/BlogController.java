package org.ch.zackblog.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.ch.zackblog.dto.BlogDTO;
import org.ch.zackblog.service.BlogService;
import org.ch.zackblog.vo.BlogVO;
import org.ch.zackblog.vo.PageVO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blog")
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;

    //新增博客
    @PostMapping
    public Map<String, Object> createBlog(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody BlogDTO dto) {
        blogService.createBlog(userId, dto);
        return Map.of(
                "code", 200,
                "msg", "发布成功"
        );
    }
    //查询所有博客列表
    @GetMapping
    public PageVO<BlogVO> getBlogList(

            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size){

        return blogService.getBlogList(page, size);
    }
    //查询单条博客详情
    @GetMapping("/detail/{blogId}")
    public BlogVO getBlogById(
            @PathVariable Long blogId) {
        return blogService.getBlogById(blogId);
    }
    //查询用户自己的博客
    @GetMapping("/my")
    public PageVO<BlogVO> getMyBlogs(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return blogService.getMyBlogs(userId, page, size);
    }
    //修改博客
    @PutMapping("/{blogId}")
    public Map<String, Object> updateBlog(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long blogId,
            @Valid @RequestBody BlogDTO dto) {
        blogService.updateBlog(userId, blogId, dto);
        return Map.of(
                "code", 200,
                "msg", "修改成功"
        );
    }
    //删除博客
    @DeleteMapping("/{blogId}")
    public Map<String, Object> deleteBlog(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long blogId) {
        blogService.deleteBlog(userId, blogId);
        return Map.of(
                "code", 200,
                "msg", "删除成功"
        );
    }

}
