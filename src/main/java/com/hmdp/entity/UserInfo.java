package com.hmdp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("tb_user_info")
@Schema(description = "用户扩展信息")
public class UserInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "user_id", type = IdType.AUTO)
    @Schema(description = "用户 ID", example = "1")
    private Long userId;

    @Schema(description = "所在城市", example = "杭州")
    private String city;

    @Schema(description = "个人介绍，不超过128字符")
    private String introduce;

    @Schema(description = "粉丝数量")
    private Integer fans;

    @Schema(description = "关注数量")
    private Integer followee;

    @Schema(description = "性别：0=男，1=女")
    private Boolean gender;

    @Schema(description = "生日")
    private LocalDate birthday;

    @Schema(description = "积分")
    private Integer credits;

    @Schema(description = "会员级别：0~9级，0=未开通")
    private Boolean level;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
