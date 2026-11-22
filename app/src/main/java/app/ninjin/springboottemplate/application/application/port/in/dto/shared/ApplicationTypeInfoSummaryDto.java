package app.ninjin.springboottemplate.application.application.port.in.dto.shared;

/**
 * 申請種別の簡易情報 DTO。
 *
 * <p>一覧画面の絞り込みセレクトで使うため、ID と名称のみを保持する。
 *
 * @param id 申請種別 ID
 * @param name 申請種別名
 */
public record ApplicationTypeInfoSummaryDto(Long id, String name) {}
