package com.hmdp.controller;


import cn.hutool.core.bean.BeanUtil;
import com.hmdp.dto.LoginFormDTO;
import com.hmdp.dto.Result;
import com.hmdp.dto.UserDTO;
import com.hmdp.entity.User;
import com.hmdp.entity.UserInfo;
import com.hmdp.service.IUserInfoService;
import com.hmdp.service.IUserService;
import com.hmdp.utils.UserHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;

@Slf4j
@RestController
@RequestMapping("/user")
@Tag(name = "用户服务", description = "用户登录、签到、信息查询等接口")
public class UserController {

    @Resource
    private IUserService userService;

    @Resource
    private IUserInfoService userInfoService;

    @PostMapping("code")
    @Operation(summary = "发送手机验证码", description = "向指定手机号发送短信验证码，验证码存入 Redis，有效期 2 分钟")
    public Result sendCode(
            @Parameter(description = "手机号码", required = true) @RequestParam("phone") String phone,
            HttpSession session) {
        return userService.sendCode(phone, session);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "通过手机号和验证码登录，返回 token。首次登录自动注册新用户")
    public Result login(
            @Parameter(description = "登录表单（手机号、验证码）", required = true) @RequestBody LoginFormDTO loginForm,
            HttpSession session){
        return userService.login(loginForm, session);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "退出当前登录状态（功能未完成）")
    public Result logout(){
        return Result.fail("功能未完成");
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的基本信息")
    public Result me(){
        UserDTO user = UserHolder.getUser();
        return Result.ok(user);
    }

    @GetMapping("/info/{id}")
    @Operation(summary = "查询用户详情", description = "根据用户 ID 查询用户扩展信息（城市、介绍、粉丝数等）")
    public Result info(
            @Parameter(description = "用户 ID", required = true) @PathVariable("id") Long userId){
        UserInfo info = userInfoService.getById(userId);
        if (info == null) {
            return Result.ok();
        }
        info.setCreateTime(null);
        info.setUpdateTime(null);
        return Result.ok(info);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据 ID 查询用户", description = "查询用户基本信息并返回 UserDTO")
    public Result queryUserById(
            @Parameter(description = "用户 ID", required = true) @PathVariable("id") Long userId){
        User user = userService.getById(userId);
        if (user == null) {
            return Result.ok();
        }
        UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
        return Result.ok(userDTO);
    }

    @PostMapping("/sign")
    @Operation(summary = "每日签到", description = "使用 Redis BitMap 记录当前用户本月签到，每天可签到一次")
    public Result sign(){
        return userService.sign();
    }

    @GetMapping("/sign/count")
    @Operation(summary = "查询连续签到天数", description = "查询当前用户本月连续签到天数，基于 Redis BitMap 位运算")
    public Result signCount(){
        return userService.signCount();
    }
}
