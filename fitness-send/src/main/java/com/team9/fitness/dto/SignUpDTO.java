package com.team9.fitness.dto;

import lombok.Data;

/**
 * 用户注册DTO
 */
@Data
public class SignUpDTO {
    private String username;
    private String password;
    private String email;
    private String confirmPassword;
}
