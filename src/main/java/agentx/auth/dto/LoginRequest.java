/*
 * =============================================================================
 * 文件：auth/dto/LoginRequest.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：登录请求：用户名和密码。
 * =============================================================================
 */
package agentx.auth.dto;

import lombok.Data;

/**
 * 登录请求。
 */
@Data
public class LoginRequest {

    private String username;

    private String password;
}
