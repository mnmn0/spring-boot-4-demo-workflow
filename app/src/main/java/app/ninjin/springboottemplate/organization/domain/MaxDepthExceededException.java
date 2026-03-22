package app.ninjin.springboottemplate.organization.domain;

public class MaxDepthExceededException extends RuntimeException {

  public MaxDepthExceededException() {
    super("部署の階層は最大10階層までです");
  }
}
