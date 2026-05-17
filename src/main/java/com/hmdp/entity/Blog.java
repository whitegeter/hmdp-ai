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
@TableName("tb_blog")
@Schema(description = "探店笔记实体")
public class Blog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键", example = "4")
    private Long id;

    @Schema(description = "关联商铺 ID", example = "4")
    private Long shopId;

    @Schema(description = "作者用户 ID", example = "2")
    private Long userId;

    @TableField(exist = false)
    @Schema(description = "作者头像 URL（非数据库字段）")
    private String icon;

    @TableField(exist = false)
    @Schema(description = "作者昵称（非数据库字段）")
    private String name;

    @TableField(exist = false)
    @Schema(description = "当前用户是否已点赞（非数据库字段）")
    private Boolean isLike;

    @Schema(description = "笔记标题", example = "人均30💰杭州这家港式茶餐厅我疯狂打call‼️")
    private String title;

    @Schema(description = "探店照片，最多9张，以逗号隔开")
    private String images;

    @Schema(description = "探店的文字描述")
    private String content;

    @Schema(description = "点赞数量", example = "13")
    private Integer liked;

    @Schema(description = "评论数量")
    private Integer comments;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
