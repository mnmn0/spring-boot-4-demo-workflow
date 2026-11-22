package app.ninjin.springboottemplate.master.application.port.in.dto.shared;

/**
 * ルートテンプレート編集画面で使用するユーザー選択肢の公開 DTO。
 *
 * @param id ユーザー ID
 * @param name ユーザー名
 */
public record UserOptionDto(Long id, String name) {}
