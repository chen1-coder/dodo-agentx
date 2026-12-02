/*
 * =============================================================================
 * 文件：sys/dto/ResetPasswordDTO.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：重置密码请求体：用户 ID 和新密码。
 * =============================================================================
 */
package agentx.sys.dto;

import lombok.Data;

/**
 * 重置密码入参（明文密码直接入库）。
 */
@Data
public class ResetPasswordDTO {

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 新密码明文
     */
    private String newPassword;
}
