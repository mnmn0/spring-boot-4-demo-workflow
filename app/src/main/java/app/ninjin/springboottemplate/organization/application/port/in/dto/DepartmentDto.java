package app.ninjin.springboottemplate.organization.application.port.in.dto;

import org.jspecify.annotations.Nullable;

/**
 * 部署の公開 API 用 DTO。ドメインオブジェクトをモジュール境界に漏洩させないために使用する。
 *
 * @param id 部署 ID
 * @param name 部署名
 * @param parentDepartmentId 親部署 ID
 * @param depth 階層の深さ
 */
public record DepartmentDto(Long id, String name, @Nullable Long parentDepartmentId, int depth) {}
