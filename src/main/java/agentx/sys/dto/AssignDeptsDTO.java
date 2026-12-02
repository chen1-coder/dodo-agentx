/*
 * =============================================================================
 * 文件：sys/dto/AssignDeptsDTO.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：分配部门请求体：部门 ID 列表。
 * =============================================================================
 */
package agentx.sys.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 给用户分配部门入参。
 */
@Data
public class AssignDeptsDTO {

    private List<Long> deptIds = new ArrayList<>();
}
