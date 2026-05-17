package com.hmdp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tb_shop")
@Schema(description = "商铺实体")
public class Shop implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键", example = "1")
    private Long id;

    @Schema(description = "商铺名称", example = "103茶餐厅")
    private String name;

    @Schema(description = "商铺类型 ID", example = "1")
    private Long typeId;

    @Schema(description = "商铺图片，多个图片以逗号隔开")
    private String images;

    @Schema(description = "商圈，例如陆家嘴", example = "大关")
    private String area;

    @Schema(description = "地址", example = "金华路锦昌文华苑29号")
    private String address;

    @Schema(description = "经度", example = "120.149192")
    private Double x;

    @Schema(description = "纬度", example = "30.316078")
    private Double y;

    @Schema(description = "均价，取整数", example = "80")
    private Long avgPrice;

    @Schema(description = "销量")
    private Integer sold;

    @Schema(description = "评论数量")
    private Integer comments;

    @Schema(description = "评分，1~5分，乘10保存避免小数", example = "47")
    private Integer score;

    @Schema(description = "营业时间", example = "10:00-22:00")
    private String openHours;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @TableField(exist = false)
    @Schema(description = "距离（米），GEO 查询时动态计算，非数据库字段")
    private Double distance;
}
