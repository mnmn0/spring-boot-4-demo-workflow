package app.ninjin.springboottemplate.application.application.port.in.dto.applications;

/**
 * 申請のステータスを表す公開列挙型。
 *
 * <p>ドメイン型 {@code ApplicationStatus} と同じ値を保持する境界用 enum。他モジュールやテンプレート層に公開する。
 */
public enum ApplicationStatusDto {
  DRAFT,
  IN_PROGRESS,
  APPROVED,
  REJECTED,
  SENT_BACK
}
