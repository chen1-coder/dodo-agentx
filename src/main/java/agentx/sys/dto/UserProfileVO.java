/*
 * =============================================================================
 * 文件：sys/dto/UserProfileVO.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：用户档案展示对象：真实姓名、身份证、年龄、学历和住址。
 * =============================================================================
 */
package agentx.sys.dto;

import lombok.Data;

/**
 * 用户档案展示对象（不含 dept_id，部门走 sys_user_dept 多对多）。
 */
@Data
public class UserProfileVO {

    private String realName;

    private String idCard;

    private Integer age;

    private String education;

    private String homeAddress;
}
