package app.ninjin.springboottemplate.master.domain;

/** 条件分岐に指定されたフィールドが条件分岐に使用できない場合にスローされる例外。 */
public class InvalidConditionFieldException extends RuntimeException {

  /**
   * @param fieldName 無効なフィールド名
   */
  public InvalidConditionFieldException(String fieldName) {
    super("条件分岐に使用できないフィールドです: " + fieldName);
  }
}
