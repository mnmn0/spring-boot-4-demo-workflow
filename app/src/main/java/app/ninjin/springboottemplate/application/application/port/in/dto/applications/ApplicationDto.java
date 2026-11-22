package app.ninjin.springboottemplate.application.application.port.in.dto.applications;

import java.time.OffsetDateTime;

/**
 * 申請の公開 API 用 DTO。ドメインオブジェクトをモジュール境界に漏洩させないために使用する。
 *
 * @param id 申請 ID
 * @param applicationTypeId 申請種別 ID
 * @param applicantId 申請者のユーザー ID
 * @param title タイトル
 * @param status 申請ステータス
 * @param createdAt 作成日時
 * @param updatedAt 更新日時
 */
public record ApplicationDto(
    Long id,
    Long applicationTypeId,
    Long applicantId,
    String title,
    ApplicationStatusDto status,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
