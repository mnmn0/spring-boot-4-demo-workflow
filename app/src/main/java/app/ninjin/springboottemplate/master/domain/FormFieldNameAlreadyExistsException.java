package app.ninjin.springboottemplate.master.domain;

/** 同じ申請種別内に同名のフォームフィールドが既に存在する場合にスローされる例外。 */
public class FormFieldNameAlreadyExistsException extends RuntimeException {

  public FormFieldNameAlreadyExistsException(String fieldName) {
    super("同名のフォームフィールドが既に存在します: fieldName=" + fieldName);
  }
}
