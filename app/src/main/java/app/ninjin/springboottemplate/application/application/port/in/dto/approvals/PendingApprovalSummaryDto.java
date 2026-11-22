package app.ninjin.springboottemplate.application.application.port.in.dto.approvals;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * 承認待ち・回覧待ちサマリー DTO。
 *
 * @param stepId 承認ステップ ID
 * @param applicationId 申請 ID
 * @param title 申請タイトル
 * @param applicationTypeName 申請種別名
 * @param applicantName 申請者名
 * @param stepOrder ステップ順序
 * @param isProxy 代理承認かどうか
 * @param originalAssigneeName 代理元の担当者名（代理でない場合は null）
 * @param createdAt 申請作成日時
 */
public record PendingApprovalSummaryDto(
    Long stepId,
    Long applicationId,
    String title,
    String applicationTypeName,
    String applicantName,
    int stepOrder,
    boolean isProxy,
    @Nullable String originalAssigneeName,
    OffsetDateTime createdAt) {}
