package app.ninjin.springboottemplate.application.application.port.in.dto.proxy;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * 代理承認設定の公開 API 用 DTO。
 *
 * @param id 代理承認設定 ID
 * @param originalUserId 元の承認者のユーザー ID
 * @param proxyUserId 代理者のユーザー ID
 * @param startDate 有効期間開始日
 * @param endDate 有効期間終了日
 * @param createdAt 作成日時
 * @param updatedAt 更新日時
 */
public record ProxyApprovalDto(
    Long id,
    Long originalUserId,
    Long proxyUserId,
    LocalDate startDate,
    LocalDate endDate,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}
