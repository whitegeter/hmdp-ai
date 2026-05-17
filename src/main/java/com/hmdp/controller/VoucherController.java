package com.hmdp.controller;


import com.hmdp.dto.Result;
import com.hmdp.entity.Voucher;
import com.hmdp.service.IVoucherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/voucher")
@Tag(name = "优惠券管理", description = "普通券和秒杀券的新增与查询接口")
public class VoucherController {

    @Resource
    private IVoucherService voucherService;

    @PostMapping("seckill")
    @Operation(summary = "新增秒杀券", description = "创建新的秒杀优惠券，同时写入 tb_voucher 和 tb_seckill_voucher 两张表")
    public Result addSeckillVoucher(
            @Parameter(description = "优惠券实体（含秒杀库存、开始/结束时间等）", required = true) @RequestBody Voucher voucher) {
        voucherService.addSeckillVoucher(voucher);
        return Result.ok(voucher.getId());
    }

    @PostMapping
    @Operation(summary = "新增普通券", description = "创建一张普通代金券")
    public Result addVoucher(
            @Parameter(description = "优惠券实体", required = true) @RequestBody Voucher voucher) {
        voucherService.save(voucher);
        return Result.ok(voucher.getId());
    }

    @GetMapping("/list/{shopId}")
    @Operation(summary = "查询店铺优惠券列表", description = "根据店铺 ID 查询该店铺已上架的所有优惠券")
    public Result queryVoucherOfShop(
            @Parameter(description = "店铺 ID", required = true) @PathVariable("shopId") Long shopId) {
       return voucherService.queryVoucherOfShop(shopId);
    }
}
