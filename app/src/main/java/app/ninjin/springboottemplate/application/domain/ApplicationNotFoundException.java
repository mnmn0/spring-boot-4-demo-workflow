package app.ninjin.springboottemplate.application.domain;

/** 指定された申請が見つからない場合にスローされる例外。 */
public class ApplicationNotFoundException extends RuntimeException {

  public ApplicationNotFoundException(Long applicationId) {
    super("申請が見つかりません: ID=" + applicationId);
  }
}
