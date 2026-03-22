package app.ninjin.springboottemplate.master.domain;

/** 指定された ID の申請種別が見つからない場合にスローされる例外。 */
public class ApplicationTypeNotFoundException extends RuntimeException {

  public ApplicationTypeNotFoundException(Long id) {
    super("申請種別が見つかりません: id=" + id);
  }
}
