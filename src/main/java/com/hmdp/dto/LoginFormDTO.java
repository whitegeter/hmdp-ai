package com.hmdp.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "登录表单")
public class LoginFormDTO {
    @Schema(description = "手机号码", example = "13686869696")
    private String phone;
    @Schema(description = "短信验证码", example = "123456")
    private String code;
    @Schema(description = "密码（预留字段）")
    private String password;
}
