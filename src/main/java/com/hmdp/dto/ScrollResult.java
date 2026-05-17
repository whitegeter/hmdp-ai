package com.hmdp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "滚动分页结果")
public class ScrollResult {
    @Schema(description = "当前页数据列表")
    private List<?> list;
    @Schema(description = "本次查询的最小时间戳，作为下次查询的 lastId")
    private Long minTime;
    @Schema(description = "偏移量，用于跳过与最后一条时间戳相同的记录")
    private Integer offset;
}
