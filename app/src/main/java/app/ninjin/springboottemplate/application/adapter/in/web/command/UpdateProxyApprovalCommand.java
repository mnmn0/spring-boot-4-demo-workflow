package app.ninjin.springboottemplate.application.adapter.in.web.command;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/** 代理承認設定更新のフォームコマンド。 */
public record UpdateProxyApprovalCommand(
    @NotNull Long proxyUserId, @NotNull LocalDate startDate, @NotNull LocalDate endDate) {}
