package com.team9.fitness.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户注册DTO
 */
@Data
@Schema(description = "用户注册请求参数")
public class SignUpDTO {

    @Schema(description = "用户名", example = "testuser", required = true)
    private String username;

    @Schema(description = "密码", example = "123456", required = true)
    private String password;

    @Schema(description = "确认密码", example = "123456", required = true)
    private String confirmPassword;
}
