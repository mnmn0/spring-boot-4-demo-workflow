package app.ninjin.springboottemplate.application.domain;

/** ルート解決結果を表す値オブジェクト。テンプレートステップから実際の担当者へ解決した結果。 */
public record ResolvedStep(
    int stepOrder,
    long assigneeId,
    ApprovalStepType approvalType,
    ApprovalStepStatus initialStatus) {}
