package app.ninjin.springboottemplate.application.application.port.in.dto.applications;

import java.time.OffsetDateTime;

/**
 * 申請一覧の表示用サマリー DTO。
 *
 * @param id 申請 ID
 * @param title タイトル
 * @param applicationTypeName 申請種別名
 * @param status ステータス
 * @param createdAt 作成日時
 */
public record ApplicationSummaryDto(
    Long id,
    String title,
    String applicationTypeName,
    ApplicationStatusDto status,
    OffsetDateTime createdAt) {}
