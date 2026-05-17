package com.hmdp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户信息 DTO")
public class UserDTO {
    @Schema(description = "用户 ID", example = "1")
    private Long id;
    @Schema(description = "昵称", example = "小鱼同学")
    private String nickName;
    @Schema(description = "头像 URL", example = "/imgs/blogs/blog1.jpg")
    private String icon;
}
