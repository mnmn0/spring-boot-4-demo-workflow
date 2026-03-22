package app.ninjin.springboottemplate.master.domain;

/** 同名の申請種別が既に存在する場合にスローされる例外。 */
public class ApplicationTypeNameAlreadyExistsException extends RuntimeException {

  public ApplicationTypeNameAlreadyExistsException(String name) {
    super("同名の申請種別が既に存在します: name=" + name);
  }
}
