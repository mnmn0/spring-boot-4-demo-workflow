package app.ninjin.springboottemplate.application.adapter.in.web.command;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/** 代理承認設定作成のフォームコマンド。 */
public record CreateProxyApprovalCommand(
    @NotNull Long originalUserId,
    @NotNull Long proxyUserId,
    @NotNull LocalDate startDate,
    @NotNull LocalDate endDate) {}
