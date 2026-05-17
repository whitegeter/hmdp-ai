package com.hmdp.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hmdp.dto.Result;
import com.hmdp.dto.UserDTO;
import com.hmdp.entity.Blog;
import com.hmdp.service.IBlogService;
import com.hmdp.utils.SystemConstants;
import com.hmdp.utils.UserHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/blog")
@Tag(name = "探店笔记", description = "发布笔记、点赞、评论、关注流等接口")
public class BlogController {

    @Resource
    private IBlogService blogService;

    @PostMapping
    @Operation(summary = "发布探店笔记", description = "保存笔记并推送到粉丝的收件箱（Redis Feed 流）")
    public Result saveBlog(
            @Parameter(description = "笔记实体（标题、图片、内容等）", required = true) @RequestBody Blog blog) {
        return blogService.saveBlog(blog);
    }

    @PutMapping("/like/{id}")
    @Operation(summary = "点赞/取消点赞", description = "对探店笔记点赞或取消点赞，使用 Redis ZSet 记录点赞用户")
    public Result likeBlog(
            @Parameter(description = "笔记 ID", required = true) @PathVariable("id") Long id) {
        return blogService.likeBlog(id);
    }

    @GetMapping("/of/me")
    @Operation(summary = "查询我的笔记", description = "分页查询当前登录用户发布的探店笔记")
    public Result queryMyBlog(
            @Parameter(description = "页码", example = "1") @RequestParam(value = "current", defaultValue = "1") Integer current) {
        UserDTO user = UserHolder.getUser();
        Page<Blog> page = blogService.query()
                .eq("user_id", user.getId()).page(new Page<>(current, SystemConstants.MAX_PAGE_SIZE));
        List<Blog> records = page.getRecords();
        return Result.ok(records);
    }

    @GetMapping("/hot")
    @Operation(summary = "查询热门笔记", description = "按点赞数降序分页查询热门探店笔记")
    public Result queryHotBlog(
            @Parameter(description = "页码", example = "1") @RequestParam(value = "current", defaultValue = "1") Integer current) {
        return blogService.queryHotBlog(current);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据 ID 查询笔记详情", description = "查询探店笔记详细信息，含作者信息和当前用户是否已点赞")
    public Result queryBlogById(
            @Parameter(description = "笔记 ID", required = true) @PathVariable("id") Long id) {
        return blogService.queryBlogById(id);
    }

    @GetMapping("/likes/{id}")
    @Operation(summary = "查询笔记点赞用户", description = "查询指定笔记的 Top5 点赞用户")
    public Result queryBlogLikes(
            @Parameter(description = "笔记 ID", required = true) @PathVariable("id") Long id) {
        return blogService.queryBlogLikes(id);
    }

    @GetMapping("/of/user")
    @Operation(summary = "按用户 ID 查询笔记", description = "分页查询指定用户发布的所有探店笔记")
    public Result queryBlogByUserId(
            @Parameter(description = "页码", example = "1") @RequestParam(value = "current", defaultValue = "1") Integer current,
            @Parameter(description = "用户 ID", required = true) @RequestParam("id") Long id) {
        Page<Blog> page = blogService.query()
                .eq("user_id", id).page(new Page<>(current, SystemConstants.MAX_PAGE_SIZE));
        List<Blog> records = page.getRecords();
        return Result.ok(records);
    }

    @GetMapping("/of/follow")
    @Operation(summary = "查询关注流笔记", description = "滚动分页查询当前用户关注的好友发布的最新笔记，基于 Redis ZSet Feed 流实现")
    public Result queryBlogOfFollow(
            @Parameter(description = "上次查询的最小时间戳（首次传 0）", required = true) @RequestParam("lastId") Long max,
            @Parameter(description = "偏移量，跳过上次查询中与最后一条时间戳相同的记录数", example = "0") @RequestParam(value = "offset", defaultValue = "0") Integer offset){
        return blogService.queryBlogOfFollow(max, offset);
    }
}
