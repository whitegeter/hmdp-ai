package com.hmdp.controller;


import com.hmdp.dto.Result;
import com.hmdp.service.IFollowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/follow")
@Tag(name = "好友关注", description = "关注/取关、共同关注等接口")
public class FollowController {

    @Resource
    private IFollowService followService;

    @PutMapping("/{id}/{isFollow}")
    @Operation(summary = "关注/取关用户", description = "关注或取消关注指定用户，同步维护 DB 和 Redis Set")
    public Result follow(
            @Parameter(description = "目标用户 ID", required = true) @PathVariable("id") Long followUserId,
            @Parameter(description = "true=关注, false=取关", required = true) @PathVariable("isFollow") Boolean isFollow) {
        return followService.follow(followUserId, isFollow);
    }

    @GetMapping("/or/not/{id}")
    @Operation(summary = "查询是否已关注", description = "查询当前用户是否关注了指定用户")
    public Result isFollow(
            @Parameter(description = "目标用户 ID", required = true) @PathVariable("id") Long followUserId) {
        return followService.isFollow(followUserId);
    }

    @GetMapping("/common/{id}")
    @Operation(summary = "查询共同关注", description = "查询当前用户与指定用户的共同关注列表，基于 Redis Set 交集")
    public Result followCommons(
            @Parameter(description = "目标用户 ID", required = true) @PathVariable("id") Long id){
        return followService.followCommons(id);
    }
}
