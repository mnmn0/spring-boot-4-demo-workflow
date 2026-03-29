package app.ninjin.springboottemplate.master.domain;

/** 指定された ID のフォームフィールド定義が見つからない場合にスローされる例外。 */
public class FormFieldDefinitionNotFoundException extends RuntimeException {

  /**
   * @param id 見つからなかったフォームフィールド定義 ID
   */
  public FormFieldDefinitionNotFoundException(Long id) {
    super("フォームフィールド定義が見つかりません: id=" + id);
  }
}
