/*
 * =============================================================================
 * 文件：domain/entities/SkillInfo.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：Skill 展示信息：名称、路径、描述和启用状态。
 * =============================================================================
 */
package agentx.domain.entities;

/**
 * Skill 展示信息。
 *
 * @param name        skill 目录名，也是唯一键
 * @param skillPath   skill 目录绝对路径
 * @param description SKILL.md frontmatter 中的描述
 * @param enabled     是否启用
 */
public record SkillInfo(String name, String skillPath, String description, boolean enabled) {
}
