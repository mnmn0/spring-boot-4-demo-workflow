package app.ninjin.springboottemplate.organization.domain;

/** 部署の階層が最大深度を超過した場合にスローされる例外。 */
public class MaxDepthExceededException extends RuntimeException {

  public MaxDepthExceededException() {
    super("部署の階層は最大10階層までです");
  }
}
