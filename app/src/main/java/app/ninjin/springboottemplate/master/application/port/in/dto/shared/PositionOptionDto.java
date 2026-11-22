package app.ninjin.springboottemplate.master.application.port.in.dto.shared;

/**
 * ルートテンプレート編集画面で使用する役職選択肢の公開 DTO。
 *
 * @param id 役職 ID
 * @param name 役職名
 */
public record PositionOptionDto(Long id, String name) {}
