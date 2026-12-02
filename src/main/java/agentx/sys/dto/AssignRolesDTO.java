/*
 * =============================================================================
 * 文件：sys/dto/AssignRolesDTO.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：分配角色请求体：角色 ID 列表。
 * =============================================================================
 */
package agentx.sys.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 给用户分配角色入参。
 */
@Data
public class AssignRolesDTO {

    private List<Long> roleIds = new ArrayList<>();
}
