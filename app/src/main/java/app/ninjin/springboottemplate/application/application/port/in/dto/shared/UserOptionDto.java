package app.ninjin.springboottemplate.application.application.port.in.dto.shared;

import org.jspecify.annotations.Nullable;

/**
 * ユーザー選択肢の公開 API 用 DTO。
 *
 * <p>代理承認設定画面などで使うユーザー選択肢情報を表す。
 *
 * @param id ユーザー ID
 * @param name ユーザー名
 * @param departmentId 所属部署 ID
 * @param positionId 役職 ID
 */
public record UserOptionDto(
    Long id, String name, @Nullable Long departmentId, @Nullable Long positionId) {}
