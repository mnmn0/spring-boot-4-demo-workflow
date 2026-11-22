package app.ninjin.springboottemplate.application.application.port.in.dto.approvals;

import java.time.OffsetDateTime;

/**
 * 承認ルートの公開 API 用 DTO。
 *
 * @param id 承認ルート ID
 * @param applicationId 申請 ID
 * @param createdAt 作成日時
 */
public record ApprovalRouteDto(Long id, Long applicationId, OffsetDateTime createdAt) {}
