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
@TableName("tb_voucher")
@Schema(description = "优惠券实体")
public class Voucher implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Schema(description = "主键", example = "1")
    private Long id;

    @Schema(description = "关联商铺 ID", example = "1")
    private Long shopId;

    @Schema(description = "代金券标题", example = "50元代金券")
    private String title;

    @Schema(description = "副标题", example = "周一至周日均可使用")
    private String subTitle;

    @Schema(description = "使用规则", example = "全场通用\\n可无限叠加")
    private String rules;

    @Schema(description = "支付金额，单位：分", example = "4750")
    private Long payValue;

    @Schema(description = "抵扣金额，单位：分", example = "5000")
    private Long actualValue;

    @Schema(description = "优惠券类型：0=普通券，1=秒杀券", example = "1")
    private Integer type;

    @Schema(description = "状态：1=上架，2=下架，3=过期", example = "1")
    private Integer status;

    @TableField(exist = false)
    @Schema(description = "秒杀库存（非数据库字段，秒杀券专用）", example = "100")
    private Integer stock;

    @TableField(exist = false)
    @Schema(description = "秒杀生效时间（非数据库字段，秒杀券专用）")
    private LocalDateTime beginTime;

    @TableField(exist = false)
    @Schema(description = "秒杀失效时间（非数据库字段，秒杀券专用）")
    private LocalDateTime endTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
