package com.hmdp.controller;


import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hmdp.dto.Result;
import com.hmdp.entity.Shop;
import com.hmdp.service.IShopService;
import com.hmdp.utils.SystemConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/shop")
@Tag(name = "商铺管理", description = "商铺查询、新增、更新等接口")
public class ShopController {

    @Resource
    public IShopService shopService;

    @GetMapping("/{id}")
    @Operation(summary = "根据 ID 查询商铺详情", description = "查询商铺详细信息，使用缓存穿透保护（空值缓存）")
    public Result queryShopById(
            @Parameter(description = "商铺 ID", required = true) @PathVariable("id") Long id) {
        return shopService.queryById(id);
    }

    @PostMapping
    @Operation(summary = "新增商铺", description = "新增一个商铺信息")
    public Result saveShop(
            @Parameter(description = "商铺实体", required = true) @RequestBody Shop shop) {
        shopService.save(shop);
        return Result.ok(shop.getId());
    }

    @PutMapping
    @Operation(summary = "更新商铺信息", description = "更新商铺数据，同时删除 Redis 缓存保证数据一致性")
    public Result updateShop(
            @Parameter(description = "商铺实体（必须包含 id）", required = true) @RequestBody Shop shop) {
        return shopService.update(shop);
    }

    @GetMapping("/of/type")
    @Operation(summary = "按类型分页查询商铺", description = "根据商铺类型分页查询。传入坐标(x,y)时使用 Redis GEO 按距离排序返回附近 5km 内的商铺")
    public Result queryShopByType(
            @Parameter(description = "商铺类型 ID", required = true) @RequestParam("typeId") Integer typeId,
            @Parameter(description = "页码", example = "1") @RequestParam(value = "current", defaultValue = "1") Integer current,
            @Parameter(description = "用户经度，传入时启用附近搜索") @RequestParam(value = "x", required = false) Double x,
            @Parameter(description = "用户纬度，传入时启用附近搜索") @RequestParam(value = "y", required = false) Double y
    ) {
       return shopService.queryShopByType(typeId, current, x, y);
    }

    @GetMapping("/of/name")
    @Operation(summary = "按名称关键字搜索商铺", description = "根据商铺名称模糊匹配分页查询")
    public Result queryShopByName(
            @Parameter(description = "商铺名称关键字") @RequestParam(value = "name", required = false) String name,
            @Parameter(description = "页码", example = "1") @RequestParam(value = "current", defaultValue = "1") Integer current
    ) {
        Page<Shop> page = shopService.query()
                .like(StrUtil.isNotBlank(name), "name", name)
                .page(new Page<>(current, SystemConstants.MAX_PAGE_SIZE));
        return Result.ok(page.getRecords());
    }
}
